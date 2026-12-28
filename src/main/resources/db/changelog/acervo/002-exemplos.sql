--liquibase formatted sql

--changeset websbook:acervo-002
insert into parte (tema, ordem, disponivel) values
    ('dinheiro', 1, true),
    ('carreira', 2, true),
    ('familia', 3, false),
    ('relacionamentos', 4, false),
    ('saude-emocional', 5, false),
    ('estudos', 6, false);

insert into capitulo (id, tema, titulo, ordem) values
    ('c0000000-0000-4000-8000-000000000001', 'dinheiro', 'Dívidas', 1),
    ('c0000000-0000-4000-8000-000000000002', 'dinheiro', 'Primeiro negócio', 2),
    ('c0000000-0000-4000-8000-000000000003', 'carreira', 'Primeiro emprego', 1),
    ('c0000000-0000-4000-8000-000000000004', 'carreira', 'Mudança de área', 2);

insert into experiencia
    (id, capitulo_id, revisao_id, titulo, historia, ensinamentos, licao, idioma, anonimo, exemplo, publicada_em)
values
    ('e0000000-0000-4000-8000-000000000001', 'c0000000-0000-4000-8000-000000000001', 'a0000000-0000-4000-8000-000000000001',
     'Exemplo: A dívida que eu escondia',
     'Ninguém sabia, mas eu pagava um empréstimo com outro. Só parei quando anotei tudo num caderno e contei em casa.',
     'Juros crescem em silêncio; a conversa em casa tirou o peso.',
     'Ponha a dívida no papel e peça ajuda antes de pegar outra.',
     'pt-BR', true, true, '2026-12-01T12:00:00Z'),
    ('e0000000-0000-4000-8000-000000000002', 'c0000000-0000-4000-8000-000000000002', 'a0000000-0000-4000-8000-000000000002',
     'Exemplo: Vendi antes de montar a loja',
     'Eu queria alugar um ponto. Acabei testando as vendas pela vizinhança durante três meses.',
     'Dá para descobrir se alguém compra antes de gastar o que não tem.',
     'Teste pequeno antes de apostar grande.',
     'pt-BR', true, true, '2026-12-02T12:00:00Z'),
    ('e0000000-0000-4000-8000-000000000003', 'c0000000-0000-4000-8000-000000000003', 'a0000000-0000-4000-8000-000000000003',
     'Exemplo: A entrevista em que eu disse que não sabia',
     'Perguntaram algo que eu nunca tinha feito. Respondi que não sabia e contei como ia aprender.',
     null,
     'Ser honesto sobre o que falta abre mais porta do que fingir.',
     'pt-BR', true, true, '2026-12-03T12:00:00Z'),
    ('e0000000-0000-4000-8000-000000000004', 'c0000000-0000-4000-8000-000000000004', 'a0000000-0000-4000-8000-000000000004',
     'Exemplo: Recomecei aos quarenta',
     'Ninguém acreditava, mas eu resolvi mudar de área. Estudei à noite e comecei ajudando de graça um conhecido.',
     'Recomeçar pede paciência e uma reserva para os primeiros meses.',
     'Comece antes de largar o que paga as contas.',
     'pt-BR', true, true, '2026-12-04T12:00:00Z');
--rollback delete from experiencia where exemplo; delete from capitulo; delete from parte;
