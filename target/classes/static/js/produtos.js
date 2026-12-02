'use strict';

// Esta página usa a API GET /api/produtos que já existe no Spring Boot.
// O carrinho é demonstrativo: a finalização exibe apenas um aviso acadêmico.
const IMAGENS = {
    rum: '/imagens/rum.jpg',
    vinho: '/imagens/vinho.jpg',
    whisky: '/imagens/whisky.jpg',
    'vodka aromatizada': '/imagens/vodka-aromatizada.jpg',
    'campari tonico': '/imagens/campari-tonico.jpg'
};
const IMAGEM_PADRAO = '/imagens/produto-padrao.jpg';
const CHAVE_CARRINHO = 'brassaria-carrinho-v1';

let produtos = [];
let selecionado = null;
let carrinho = lerCarrinho();

const $ = id => document.getElementById(id);
const dinheiro = valor => Number(valor).toLocaleString('pt-BR', {style: 'currency', currency: 'BRL'});
const normalizar = texto => String(texto ?? '').normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase().trim();
const estoqueDe = produto => Math.max(0, Number(produto.estoque) || 0);
const precoDe = produto => Number(produto.precoFinal ?? produto.preco);
const produtoPorId = id => produtos.find(p => Number(p.id) === Number(id));

function lerCarrinho() {
    try {
        const dados = JSON.parse(localStorage.getItem(CHAVE_CARRINHO) || '[]');
        if (!Array.isArray(dados)) return [];
        return dados.filter(i => Number.isSafeInteger(Number(i.id)) && Number.isInteger(i.quantidade) && i.quantidade > 0)
            .map(i => ({id: Number(i.id), quantidade: i.quantidade}));
    } catch { return []; }
}
function salvarCarrinho() {
    try { localStorage.setItem(CHAVE_CARRINHO, JSON.stringify(carrinho)); } catch { /* carrinho funciona nesta aba sem armazenamento */ }
}
function elemento(tag, classe, conteudo) {
    const item = document.createElement(tag);
    if (classe) item.className = classe;
    if (conteudo !== undefined) item.textContent = conteudo;
    return item;
}
function imagemDaBebida(produto) {
    const nome = normalizar(produto.nome);
    const categoria = normalizar(produto.categoria);
    if (IMAGENS[nome]) return IMAGENS[nome];
    if (categoria.includes('lager')) return '/imagens/lager.jpg';
    if (categoria.includes('ale')) return '/imagens/ale.jpg';
    if (categoria.includes('hidromel')) return '/imagens/hidromel.jpg';
    return IMAGEM_PADRAO;
}
// O upload é identificado pelo ID, sem precisar guardar caminhos no MySQL.
// Uma versão por carregamento evita exibir fotos antigas após uma substituição.
const VERSAO_FOTOS = Date.now();

function aplicarFotografia(img, produto) {
    const id = Number(produto.id);
    const personalizacao = Number.isSafeInteger(id) && id > 0
        ? `/uploads/produtos/produto-${id}.png?v=${VERSAO_FOTOS}`
        : null;
    const opcoes = [personalizacao, imagemDaBebida(produto), IMAGEM_PADRAO]
        .filter((url, i, lista) => url && lista.indexOf(url) === i);
    let tentativa = 0;

    img.onerror = () => {
        tentativa++;
        if (tentativa < opcoes.length) {
            img.src = opcoes[tentativa];
        } else {
            // Evita uma sequência infinita de falhas se a imagem padrão sumiu.
            img.onerror = null;
            img.removeAttribute('src');
        }
    };
    img.src = opcoes[0];
}
function foto(produto) {
    const img = elemento('img');
    img.alt = `Fotografia de ${produto.nome}`;
    img.loading = 'lazy';
    aplicarFotografia(img, produto);
    return img;
}
function elementosPreco(produto) {
    const grupo = elemento('div', 'precos');
    const precoOriginal = Number(produto.preco);
    if (precoDe(produto) < precoOriginal) grupo.append(elemento('span', 'preco-original', dinheiro(precoOriginal)));
    grupo.append(elemento('strong', 'preco-atual', dinheiro(precoDe(produto))));
    return grupo;
}
function mostrarDetalhe(id, atualizarEndereco = false) {
    const produto = produtoPorId(id);
    if (!produto) return;
    selecionado = produto;
    $('detalhe').hidden = false;
    $('titulo-detalhe').textContent = produto.nome;
    $('detalhe-categoria').textContent = produto.categoria || 'Bebida artesanal';
    const img = $('detalhe-imagem');
    img.alt = `Fotografia de ${produto.nome}`;
    aplicarFotografia(img, produto);
    $('detalhe-preco').replaceChildren(...elementosPreco(produto).childNodes);
    const percentual = Number(produto.descontoPercentual ?? 0);
    $('detalhe-promocao').textContent = percentual > 0
        ? `${percentual}% de desconto — ${produto.promocao || 'Promoção vigente'}` : 'Preço normal';
    const estoque = estoqueDe(produto);
    $('detalhe-estoque').textContent = estoque > 0 ? `Estoque disponível: ${estoque}` : 'Produto esgotado';
    $('detalhe-quantidade').max = String(Math.max(1, estoque));
    $('detalhe-quantidade').value = '1';
    $('adicionar-detalhe').disabled = estoque === 0;
    if (atualizarEndereco) {
        const url = new URL(window.location.href);
        url.searchParams.set('id', produto.id);
        window.history.pushState({}, '', url);
        $('detalhe').scrollIntoView({behavior: 'smooth', block: 'start'});
    }
}
function montarCard(produto) {
    const card = elemento('article', 'cartao');
    card.append(foto(produto));
    const corpo = elemento('div', 'cartao-corpo');
    corpo.append(elemento('h3', '', produto.nome));
    corpo.append(elemento('p', 'categoria', produto.categoria || 'Bebida'));
    corpo.append(elementosPreco(produto));
    const desconto = Number(produto.descontoPercentual ?? 0);
    if (desconto > 0) corpo.append(elemento('span', 'selo', `${desconto}% OFF`));
    const estoque = estoqueDe(produto);
    corpo.append(elemento('p', 'estoque', estoque > 0 ? `Estoque: ${estoque}` : 'Esgotado'));
    const acoes = elemento('div', 'cartao-acoes');
    const ver = elemento('button', 'botao-linha', 'Ver detalhes');
    ver.type = 'button';
    ver.addEventListener('click', () => mostrarDetalhe(produto.id, true));
    const adicionar = elemento('button', 'botao-ouro', 'Adicionar');
    adicionar.type = 'button';
    adicionar.disabled = estoque === 0;
    adicionar.addEventListener('click', () => adicionarAoCarrinho(produto.id, 1));
    acoes.append(ver, adicionar);
    corpo.append(acoes);
    card.append(corpo);
    return card;
}
function renderizarCatalogo() {
    const termo = normalizar($('busca-produtos').value);
    const categoria = $('filtro-categoria').value;
    const filtrados = produtos.filter(p =>
        (!categoria || p.categoria === categoria) &&
        (!termo || normalizar(`${p.nome} ${p.categoria}`).includes(termo))
    );
    $('lista-produtos').replaceChildren(...filtrados.map(montarCard));
    $('contagem-produtos').textContent = `${filtrados.length} bebida(s)`;
    $('nenhum-produto').hidden = filtrados.length !== 0;
}
function montarCategorias() {
    const categorias = [...new Set(produtos.map(p => p.categoria).filter(Boolean))].sort((a,b)=>a.localeCompare(b,'pt-BR'));
    for (const categoria of categorias) {
        const opcao = elemento('option', '', categoria);
        opcao.value = categoria;
        $('filtro-categoria').append(opcao);
    }
}
function adicionarAoCarrinho(id, quantidade) {
    const produto = produtoPorId(id);
    if (!produto) return;
    const estoque = estoqueDe(produto);
    const atual = carrinho.find(item => item.id === Number(id));
    const jaSelecionados = atual ? atual.quantidade : 0;
    const desejados = Math.trunc(Number(quantidade));
    if (!Number.isFinite(desejados) || desejados < 1) {
        $('mensagem').textContent = 'Informe uma quantidade válida.';
        return;
    }
    if (estoque === 0 || jaSelecionados + desejados > estoque) {
        $('mensagem').textContent = `Quantidade indisponível para ${produto.nome}. Estoque máximo: ${estoque}.`;
        return;
    }
    if (atual) atual.quantidade += desejados;
    else carrinho.push({id: Number(id), quantidade: desejados});
    salvarCarrinho();
    renderizarCarrinho();
    $('mensagem').textContent = `${produto.nome} adicionado ao carrinho.`;
}
function alterarQuantidade(id, diferenca) {
    const item = carrinho.find(i => i.id === id);
    if (!item) return;
    const produto = produtoPorId(id);
    if (!produto) return;
    const nova = item.quantidade + diferenca;
    if (nova > estoqueDe(produto)) return;
    if (nova <= 0) carrinho = carrinho.filter(i => i.id !== id);
    else item.quantidade = nova;
    salvarCarrinho();
    renderizarCarrinho();
}
function renderizarCarrinho() {
    // Descarta itens que foram excluídos do banco ou ficaram sem estoque.
    carrinho = carrinho.filter(i => produtoPorId(i.id) && estoqueDe(produtoPorId(i.id)) > 0);
    carrinho.forEach(i => { i.quantidade = Math.min(i.quantidade, estoqueDe(produtoPorId(i.id))); });
    salvarCarrinho();
    const area = $('itens-carrinho');
    area.replaceChildren();
    let subtotal = 0, totalItens = 0;
    for (const item of carrinho) {
        const produto = produtoPorId(item.id);
        subtotal += precoDe(produto) * item.quantidade;
        totalItens += item.quantidade;
        const linha = elemento('div','item-carrinho');
        linha.append(elemento('strong','',produto.nome));
        linha.append(elemento('span','valor',`${dinheiro(precoDe(produto))} cada`));
        const controles = elemento('div','controle-quantidade');
        const diminuir = elemento('button','','−');
        diminuir.type='button'; diminuir.setAttribute('aria-label',`Diminuir ${produto.nome}`);
        diminuir.addEventListener('click',()=>alterarQuantidade(item.id,-1));
        const quantidade = elemento('span','',String(item.quantidade));
        const aumentar = elemento('button','','+');
        aumentar.type='button'; aumentar.disabled=item.quantidade>=estoqueDe(produto);
        aumentar.setAttribute('aria-label',`Aumentar ${produto.nome}`);
        aumentar.addEventListener('click',()=>alterarQuantidade(item.id,1));
        const remover = elemento('button','remover','Remover');
        remover.type='button'; remover.addEventListener('click',()=>{
            carrinho=carrinho.filter(i=>i.id!==item.id);salvarCarrinho();renderizarCarrinho();
        });
        controles.append(diminuir,quantidade,aumentar,remover);
        linha.append(controles);
        area.append(linha);
    }
    if (!carrinho.length) area.append(elemento('p','texto-secundario','Seu carrinho está vazio.'));
    $('quantidade-carrinho').textContent = String(totalItens);
    $('subtotal').textContent = dinheiro(subtotal);
}
async function iniciar() {
    try {
        const resposta = await fetch('/api/produtos');
        if (!resposta.ok) throw new Error(`HTTP ${resposta.status}`);
        const dados = await resposta.json();
        if (!Array.isArray(dados)) throw new Error('Resposta inesperada da API.');
        produtos = dados;
        montarCategorias();
        renderizarCatalogo();
        renderizarCarrinho();
        const id = Number(new URLSearchParams(window.location.search).get('id'));
        if (Number.isSafeInteger(id) && produtoPorId(id)) mostrarDetalhe(id);
        else if (produtos.length) mostrarDetalhe(produtos[0].id);
        $('mensagem').textContent = produtos.length ? '' : 'Nenhuma bebida cadastrada no momento.';
    } catch (erro) {
        console.error(erro);
        $('mensagem').textContent = 'Não foi possível carregar as bebidas. Confira se a API /api/produtos está funcionando.';
    }
}
// A finalização é apenas uma demonstração; nenhum pedido é enviado ao backend.
const modalAcademico = $('aviso-academico');
$('finalizar-compra').addEventListener('click', () => {
    if (!modalAcademico.open) modalAcademico.showModal();
});
$('fechar-aviso').addEventListener('click', () => modalAcademico.close());
$('fechar-aviso-x').addEventListener('click', () => modalAcademico.close());
// O próprio <dialog> já permite fechar com a tecla Escape.

$('busca-produtos').addEventListener('input', renderizarCatalogo);
$('filtro-categoria').addEventListener('change', renderizarCatalogo);
$('adicionar-detalhe').addEventListener('click',()=>{
    if (selecionado) adicionarAoCarrinho(selecionado.id, $('detalhe-quantidade').value);
});
window.addEventListener('popstate',()=>{
    const id = Number(new URLSearchParams(window.location.search).get('id'));
    if (produtoPorId(id)) mostrarDetalhe(id);
});
iniciar();
