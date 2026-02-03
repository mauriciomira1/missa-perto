create table users (
  id uuid primary key,
  email varchar(255) not null unique,
  password_hash varchar(255) not null,
  role varchar(30) not null,
  created_at timestamptz not null,
  updated_at timestamptz not null
);

create table parishes (
  id uuid primary key,
  name varchar(255) not null,
  city varchar(255) not null,
  state varchar(2) not null,
  address_line varchar(255) not null,
  lat double precision not null,
  lng double precision not null,
  osm_type varchar(20) not null,
  osm_id bigint not null,
  phone varchar(255),
  website varchar(255),
  status varchar(20) not null,
  claimed_by_user_id uuid,
  created_at timestamptz not null,
  updated_at timestamptz not null,
  unique (osm_type, osm_id)
);

create index idx_parishes_city_state on parishes (city, state);

create table schedules (
  id uuid primary key,
  parish_id uuid not null references parishes(id),
  type varchar(20) not null,
  weekday integer,
  date date,
  start_time time not null,
  end_time time,
  note varchar(255),
  active boolean not null,
  created_at timestamptz not null,
  updated_at timestamptz not null
);

create index idx_schedules_parish on schedules (parish_id);

create table schedule_audit (
  id uuid primary key,
  schedule_id uuid not null,
  parish_id uuid not null,
  action varchar(20) not null,
  before_json text,
  after_json text,
  actor_user_id uuid,
  created_at timestamptz not null,
  updated_at timestamptz not null
);

create index idx_schedule_audit_parish on schedule_audit (parish_id);
