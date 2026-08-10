create table quiz_question (
    id bigserial primary key,
    content_title varchar(255) not null,
    prompt varchar(500) not null,
    answer text not null,
    image_url text not null,
    clip_url text,
    youtube_url text not null,
    timestamp_seconds integer not null default 0,
    member_name varchar(100),
    source_type varchar(50),
    is_active boolean not null default true,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table quiz_session (
    id uuid primary key,
    started_at timestamptz not null default now(),
    finished_at timestamptz,
    total_questions integer not null default 5,
    correct_count integer not null default 0,
    close_count integer not null default 0,
    wrong_count integer not null default 0
);

create table quiz_session_question (
    id bigserial primary key,
    session_id uuid not null references quiz_session(id) on delete cascade,
    question_id bigint not null references quiz_question(id),
    question_order integer not null,
    created_at timestamptz not null default now(),
    constraint uq_session_question_order unique (session_id, question_order),
    constraint uq_session_question_pair unique (session_id, question_id)
);

create table quiz_attempt (
    id bigserial primary key,
    session_id uuid not null references quiz_session(id) on delete cascade,
    question_id bigint not null references quiz_question(id),
    question_order integer not null,
    given_answer text,
    normalized_answer text,
    similarity integer not null,
    judgement varchar(20) not null,
    score integer not null default 0,
    created_at timestamptz not null default now(),
    constraint uq_attempt_session_order unique (session_id, question_order)
);

create index idx_quiz_question_active on quiz_question(is_active);
create index idx_quiz_session_question_session on quiz_session_question(session_id);
create index idx_quiz_attempt_session on quiz_attempt(session_id);
