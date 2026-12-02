'use strict';
// Painel acadêmico: autenticação/autorização é validada no servidor (Spring Security).
const $ = id => document.getElementById(id);
const formatoMoeda = numero => Number(numero).toLocaleString('pt-BR',{style:'currency',currency:'BRL'});
const pagina = document.body.dataset.page;
let produtos = [];
let eventos = [];

function mensagem(texto, erro=false){
  const el=$('mensagem');
  if(!el) return;
  el.textContent=texto;
  el.classList.toggle('erro',erro);
}

async function csrfToken(){
  const r=await fetch('/api/csrf',{credentials:'same-origin',cache:'no-store'});
  if(!r.ok) throw new Error('Não foi possível carregar a proteção do formulário.');
  return r.json();
}

async function consulta(url){
  const r=await fetch(url,{credentials:'same-origin'});
  if(r.redirected && r.url.includes('/login.html')){
    location.href='/login.html';
    throw new Error('Sessão expirada.');
  }
  if(!r.ok) throw new Error('Erro HTTP '+r.status+' ao consultar o servidor.');
  return r.json();
}

async function alteracao(url,metodo,dados){
  const csrf=await csrfToken();
  const r=await fetch(url,{
    method:metodo,
    credentials:'same-origin',
    headers:{'Content-Type':'application/json',[csrf.headerName]:csrf.token},
    body:metodo==='DELETE'?undefined:JSON.stringify(dados)
  });
  if(r.redirected && r.url.includes('/login.html')){
    location.href='/login.html';
    throw new Error('Sessão expirada.');
  }
  if(!r.ok){
    let detalhe='';
    try {const body=await r.json(); detalhe=body.detail||body.message||body.error||'';} catch(_){}
    throw new Error(`Operação não concluída (HTTP ${r.status}). ${detalhe}`.trim());
  }
  return r.status===204?null:r.json();
}


// Upload protegido: o primeiro POST salva o registro, o segundo envia sua fotografia.
// O campo FormData deve ter o mesmo nome @RequestParam("arquivo") do ImagemController.
const LIMITE_IMAGEM = 5 * 1024 * 1024;
const TIPOS_IMAGEM = new Set(['image/jpeg', 'image/png']);
const urlsPrevia = new Map();

function validarArquivoImagem(idCampo){
  const arquivo = $(idCampo)?.files?.[0] ?? null;
  if(!arquivo) return null;
  if(!TIPOS_IMAGEM.has(arquivo.type)){
    throw new Error('Selecione uma fotografia JPG ou PNG.');
  }
  if(arquivo.size === 0 || arquivo.size > LIMITE_IMAGEM){
    throw new Error('A fotografia deve ter entre 1 byte e 5 MB.');
  }
  return arquivo;
}

function limparPrevia(inputId, imagemId){
  const url = urlsPrevia.get(inputId);
  if(url) URL.revokeObjectURL(url);
  urlsPrevia.delete(inputId);
  $(inputId).value = '';
  $(imagemId).removeAttribute('src');
  $(imagemId).hidden = true;
}

function prepararPrevia(inputId, imagemId){
  const input = $(inputId);
  const preview = $(imagemId);
  input.addEventListener('change', () => {
    const antiga = urlsPrevia.get(inputId);
    if(antiga) URL.revokeObjectURL(antiga);
    urlsPrevia.delete(inputId);
    preview.removeAttribute('src');
    preview.hidden = true;
    try {
      const arquivo = validarArquivoImagem(inputId);
      if(!arquivo) return;
      const url = URL.createObjectURL(arquivo);
      urlsPrevia.set(inputId, url);
      preview.src = url;
      preview.hidden = false;
    } catch(erro){
      input.value = '';
      mensagem(erro.message, true);
    }
  });
}

async function enviarImagem(tipo, id, arquivo){
  const csrf = await csrfToken();
  const dados = new FormData();
  dados.append('arquivo', arquivo);

  const resposta = await fetch(`/api/admin/imagens/${tipo}/${encodeURIComponent(id)}`, {
    method: 'POST',
    credentials: 'same-origin',
    headers: { [csrf.headerName]: csrf.token },
    // Não adicione Content-Type: o navegador cria o boundary do multipart.
    body: dados
  });

  if(resposta.redirected && resposta.url.includes('/login.html')){
    location.href = '/login.html';
    throw new Error('Sessão expirada. Faça login novamente.');
  }
  if(!resposta.ok){
    let detalhe = '';
    try {
      const corpo = await resposta.json();
      detalhe = corpo.detail || corpo.message || corpo.error || '';
    } catch(_) {}
    throw new Error(`Falha no upload (HTTP ${resposta.status}). ${detalhe}`.trim());
  }
  return resposta.json();
}

function celula(linha,valor){
  const td=document.createElement('td');
  td.textContent=String(valor ?? '—');
  linha.append(td);
}

function botoes(linha,editar,excluir){
  const td=document.createElement('td');
  const area=document.createElement('div');
  area.className='tabela-acoes';
  const botaoEditar=document.createElement('button');
  botaoEditar.type='button';botaoEditar.textContent='Editar';botaoEditar.className='secundario';
  botaoEditar.addEventListener('click',editar);
  const botaoExcluir=document.createElement('button');
  botaoExcluir.type='button';botaoExcluir.textContent='Excluir';botaoExcluir.className='perigo';
  botaoExcluir.addEventListener('click',excluir);
  area.append(botaoEditar,botaoExcluir);td.append(area);linha.append(td);
}

async function prepararLogin(){
  const params=new URLSearchParams(location.search);
  if(params.has('erro')) mensagem('Usuário ou senha incorretos.',true);
  if(params.has('saiu')) mensagem('Sessão encerrada com segurança.');
  try{
    const token=await csrfToken();
    $('csrf-login').value=token.token;
    $('entrar').disabled=false;
  }catch(erro){mensagem(erro.message,true);}
}

async function prepararLogout(){
  const token=await csrfToken();
  for(const campo of document.querySelectorAll('.csrf-logout')){
    campo.value=token.token;
    campo.closest('form').querySelector('button').disabled=false;
  }
}

function limparProduto(){
  $('form-produto').reset();$('produto-id').value='';
  $('titulo-form').textContent='Nova bebida';
  limparPrevia('produto-imagem', 'produto-preview');
}

function editarProduto(produto){
  $('produto-id').value=produto.id;
  $('produto-nome').value=produto.nome;
  $('produto-categoria').value=produto.categoria;
  $('produto-preco').value=produto.preco;
  $('produto-estoque').value=produto.estoque;
  $('produto-evento').value=produto.eventoId ?? '';
  $('titulo-form').textContent='Editar bebida #'+produto.id;
  limparPrevia('produto-imagem', 'produto-preview');
  $('form-produto').scrollIntoView({behavior:'smooth'});
}

function renderizarProdutos(){
  const tbody=$('lista-produtos');tbody.replaceChildren();
  if(produtos.length===0){const tr=document.createElement('tr');celula(tr,'Nenhuma bebida cadastrada.');tbody.append(tr);return;}
  for(const p of produtos){
    const tr=document.createElement('tr');
    celula(tr,p.nome);celula(tr,p.categoria);celula(tr,formatoMoeda(p.preco));celula(tr,p.estoque);
    botoes(tr,()=>editarProduto(p),async()=>{
      if(!confirm(`Excluir ${p.nome}? Esta operação não poderá ser desfeita.`))return;
      try{await alteracao(`/api/admin/produtos/${p.id}`,'DELETE');mensagem('Bebida excluída.');await carregarProdutos();limparProduto();}
      catch(e){mensagem(e.message,true);}
    });
    tbody.append(tr);
  }
}

async function carregarProdutos(){
  produtos=await consulta('/api/admin/produtos');
  renderizarProdutos();
}

async function prepararProdutos(){
  try{
    await prepararLogout();
    eventos=await consulta('/api/admin/eventos');
    const select=$('produto-evento');
    for(const e of eventos){
      const opcao=document.createElement('option');opcao.value=String(e.id);opcao.textContent=e.nome;
      select.append(opcao);
    }
    await carregarProdutos();
  }catch(e){mensagem(e.message,true);}
  prepararPrevia('produto-imagem', 'produto-preview');
  $('cancelar-produto').addEventListener('click',limparProduto);
  $('form-produto').addEventListener('submit',async ev=>{
    ev.preventDefault();
    const id=$('produto-id').value;
    const dados={
      nome:$('produto-nome').value.trim(),
      categoria:$('produto-categoria').value.trim(),
      preco:Number($('produto-preco').value),
      estoque:Number($('produto-estoque').value),
      eventoId:$('produto-evento').value?Number($('produto-evento').value):null
    };
    try{
      const arquivo = validarArquivoImagem('produto-imagem');
      const salvo = await alteracao(
        id ? `/api/admin/produtos/${id}` : '/api/admin/produtos',
        id ? 'PUT' : 'POST', dados
      );
      // O ID vem da resposta do AdminController (ProdutoSaida).
      if(arquivo){
        try {
          await enviarImagem('produtos', salvo.id, arquivo);
        } catch(erroUpload){
          // Mantém o ID para uma nova tentativa sem criar produto duplicado.
          $('produto-id').value = String(salvo.id);
          $('titulo-form').textContent = 'Editar bebida #'+salvo.id;
          await carregarProdutos();
          mensagem(`Bebida salva, mas a fotografia falhou: ${erroUpload.message}. Corrija a foto e salve novamente.`, true);
          return;
        }
      }
      limparProduto();
      await carregarProdutos();
      mensagem((id ? 'Bebida atualizada.' : 'Bebida cadastrada.') + (arquivo ? ' Fotografia enviada.' : ' Sem nova fotografia.'));
    }catch(e){mensagem(e.message,true);}
  });
}

function limparEvento(){
  $('form-evento').reset();$('evento-id').value='';
  $('titulo-form').textContent='Novo evento';
  limparPrevia('evento-imagem', 'evento-preview');
}

function editarEvento(e){
  $('evento-id').value=e.id;
  $('evento-nome').value=e.nome;
  $('evento-descricao').value=e.descricao;
  $('evento-inicio').value=e.dataInicio;
  $('evento-termino').value=e.dataTermino;
  $('evento-desconto').value=e.descontoPercentual;
  $('evento-recorrente').checked=Boolean(e.recorrenciaAnual);
  $('evento-geral').checked=Boolean(e.promocaoGeral);
  $('titulo-form').textContent='Editar evento #'+e.id;
  limparPrevia('evento-imagem', 'evento-preview');
  $('form-evento').scrollIntoView({behavior:'smooth'});
}

function renderizarEventos(){
  const tbody=$('lista-eventos');tbody.replaceChildren();
  if(eventos.length===0){const tr=document.createElement('tr');celula(tr,'Nenhum evento cadastrado.');tbody.append(tr);return;}
  for(const e of eventos){
    const tr=document.createElement('tr');
    celula(tr,e.nome);celula(tr,e.dataInicio);celula(tr,e.dataTermino);
    celula(tr,`${Number(e.descontoPercentual)}%`);
    botoes(tr,()=>editarEvento(e),async()=>{
      if(!confirm(`Excluir o evento ${e.nome}?`))return;
      try{await alteracao(`/api/admin/eventos/${e.id}`,'DELETE');mensagem('Evento excluído.');await carregarEventos();limparEvento();}
      catch(err){mensagem('Não foi possível excluir. Se o evento estiver ligado a uma bebida, desvincule-a primeiro. '+err.message,true);}
    });
    tbody.append(tr);
  }
}

async function carregarEventos(){
  eventos=await consulta('/api/admin/eventos');renderizarEventos();
}

async function prepararEventos(){
  try{await prepararLogout();await carregarEventos();}
  catch(e){mensagem(e.message,true);}
  prepararPrevia('evento-imagem', 'evento-preview');
  $('cancelar-evento').addEventListener('click',limparEvento);
  $('form-evento').addEventListener('submit',async ev=>{
    ev.preventDefault();
    const id=$('evento-id').value;
    const dados={
      nome:$('evento-nome').value.trim(),
      descricao:$('evento-descricao').value.trim(),
      dataInicio:$('evento-inicio').value,
      dataTermino:$('evento-termino').value,
      descontoPercentual:Number($('evento-desconto').value),
      recorrenciaAnual:$('evento-recorrente').checked,
      promocaoGeral:$('evento-geral').checked
    };
    try{
      const arquivo = validarArquivoImagem('evento-imagem');
      const salvo = await alteracao(
        id ? `/api/admin/eventos/${id}` : '/api/admin/eventos',
        id ? 'PUT' : 'POST', dados
      );
      if(arquivo){
        try {
          await enviarImagem('eventos', salvo.id, arquivo);
        } catch(erroUpload){
          $('evento-id').value = String(salvo.id);
          $('titulo-form').textContent = 'Editar evento #'+salvo.id;
          await carregarEventos();
          mensagem(`Evento salvo, mas a fotografia falhou: ${erroUpload.message}. Corrija a foto e salve novamente.`, true);
          return;
        }
      }
      limparEvento();
      await carregarEventos();
      mensagem((id ? 'Evento atualizado.' : 'Evento cadastrado.') + (arquivo ? ' Fotografia enviada.' : ' Sem nova fotografia.'));
    }catch(e){mensagem(e.message,true);}
  });
}

if(pagina==='login') prepararLogin();
if(pagina==='produtos') prepararProdutos();
if(pagina==='eventos') prepararEventos();
