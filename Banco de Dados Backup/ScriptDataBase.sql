create database brassaria_internacional character set utf8mb4 collate utf8mb4_unicode_ci;

use brassaria_internacional;

/*-----TABELA PRODUTOS-----*/
create table produtos(cod int primary key auto_increment, nome varchar(90), categoria varchar(90), preco decimal(6,2), estoque int);

insert into produtos(nome, categoria, preco, estoque) values('Brassaria Imperial', 'Cerveja Lager', 19.90, 100), ('Brassaria Medieval', 'Cerveja Ale', 24.50, 80), ('Brassaria Rubra' , 'Hidromel', 32.00, 50);

select * from produtos;

CREATE TABLE eventos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    descricao TEXT NOT NULL,
    data_inicio DATE NOT NULL,
    data_termino DATE NOT NULL,

    CONSTRAINT chk_datas_evento
    CHECK (data_termino >= data_inicio)
);

INSERT INTO eventos
(nome, descricao, data_inicio, data_termino)
VALUES(
    'Halloween da Brassaria',
    'Uma celebração de Halloween com decoração medieval sombria e bebidas especiais.',
    '2026-10-25',
    '2026-11-01'
), (
    '780 Anos da Brassaria',
    'Celebração dos 780 anos da Brassaria Internacional, fundada em 1246.',
    '2026-11-20',
    '2026-12-05'
), (
    'Natal da Brassaria',
    'Celebração natalina com ambiente festivo e bebidas sazonais.',
    '2026-12-15',
    '2026-12-26'
),(
    'Ano Novo da Brassaria',
    'Celebração especial de encerramento do ano e boas-vindas a 2027.',
    '2026-12-29',
    '2027-01-02'
);

ALTER TABLE produtos
ADD COLUMN evento_id INT NULL,
ADD CONSTRAINT fk_produto_evento
FOREIGN KEY (evento_id)
REFERENCES eventos(id);

INSERT INTO produtos
(nome, categoria, preco, estoque, evento_id)
VALUES
('Rum', 'Rum', 42.90, 50, 1),
('Vinho', 'Vinho', 49.90, 60, 1),
('Whisky', 'Whisky', 64.90, 40, 1),
('Vodka Aromatizada', 'Vodka', 29.90, 70, 3),
('Campari Tônico', 'Coquetel', 27.90, 70, 3);

SELECT
    p.cod,
    p.nome,
    p.categoria,
    p.preco,
    p.estoque,
    e.nome AS evento

FROM produtos p

LEFT JOIN eventos e
    ON p.evento_id = e.id

ORDER BY p.cod;

SELECT
    cod,
    nome,
    categoria,
    preco,
    estoque,
    evento_id
FROM produtos;

/*-----TABELA EVENTOS-----*/
SELECT * FROM eventos;
SHOW COLUMNS FROM eventos;

/* CURDATE() retorna a data atual do servidor MySQL.

CASE funciona de forma semelhante ao if / else if / else que utilizamos nas linguagens de programação.

A consulta verifica três possibilidades:
- Se a data atual for anterior ao início, o evento está Em breve.
- Se a data atual for posterior ao término, o evento está Encerrado.
- Caso contrário, está Ativo. */
SELECT
    id,
    nome,
    descricao,
    data_inicio,
    data_termino,
    
    CASE
        WHEN CURDATE() < data_inicio
            THEN 'Em breve'

        WHEN CURDATE() > data_termino
            THEN 'Encerrado'

        ELSE 'Ativo'
    END AS situacao

FROM eventos
ORDER BY data_inicio;

/*O tipo BOOLEAN funciona como um valor lógico:
- TRUE (1): o evento se repete todos os anos.
- FALSE (0): o evento acontece apenas uma vez.*/
ALTER TABLE eventos
ADD COLUMN recorrencia_anual
BOOLEAN NOT NULL DEFAULT FALSE;

/*Agora estamos informando:
"Atualize a coluna recorrencia_anual somente nos registros cujos identificadores sejam 1, 2, 3 ou 4."
Como id é uma chave primária, essa condição é compatível com o modo de atualização segura.*/
UPDATE eventos
SET recorrencia_anual = TRUE
WHERE id IN (1, 2, 3, 4);

UPDATE eventos
SET
    nome = 'Aniversário da Brassaria',
    descricao = 'Celebração anual da história, tradição e produção artesanal da Brassaria Internacional.'
WHERE id = 2;

/*Criamos dois atributos:
- desconto_percentual: determina a porcentagem oferecida pelo evento.
- promocao_geral: identifica se o desconto vale para todas as bebidas ou apenas para as relacionadas ao evento.*/
ALTER TABLE eventos
ADD COLUMN desconto_percentual
    DECIMAL(5,2) NOT NULL DEFAULT 0.00,
ADD COLUMN promocao_geral
    BOOLEAN NOT NULL DEFAULT FALSE;
    

UPDATE eventos
SET
    desconto_percentual = CASE id
        WHEN 1 THEN 10.00
        WHEN 2 THEN 20.00
        WHEN 3 THEN 10.00
        WHEN 4 THEN 15.00
    END,

    promocao_geral = CASE
        WHEN id IN (2, 4) THEN TRUE
        ELSE FALSE
    END

WHERE id IN (1, 2, 3, 4);

SELECT
    id,
    nome,
    descricao,
    data_inicio,
    data_termino,
    recorrencia_anual,
    desconto_percentual,
    promocao_geral
FROM eventos;

SELECT id, nome, desconto_percentual,
       promocao_geral
FROM eventos;