--liquibase formatted sql

--changeset websbook:acervo-001
create table parte (
    tema       varchar(20) primary key,
    ordem      integer     not null unique,
    disponivel boolean     not null
);

create table capitulo (
    id     uuid         primary key,
    tema   varchar(20)  not null references parte (tema),
    titulo varchar(150) not null,
    ordem  integer      not null,
    unique (tema, ordem)
);

create table experiencia (
    id           uuid         primary key,
    capitulo_id  uuid         not null references capitulo (id),
    revisao_id   uuid         not null,
    titulo       varchar(150) not null,
    historia     text         not null,
    ensinamentos text,
    licao        text         not null,
    idioma       varchar(5)   not null check (idioma in ('pt-BR', 'en', 'es')),
    anonimo      boolean      not null,
    exemplo      boolean      not null default false,
    publicada_em timestamptz  not null
);

create index experiencia_capitulo on experiencia (capitulo_id);
create index experiencia_publicada on experiencia (publicada_em desc, id);
--rollback drop table experiencia; drop table capitulo; drop table parte;
