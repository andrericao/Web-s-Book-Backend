--liquibase formatted sql

--changeset websbook:acervo-002-temas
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
--rollback delete from capitulo; delete from parte;
