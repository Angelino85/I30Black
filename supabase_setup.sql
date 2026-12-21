create table if not exists public.usuarios_launcher (
  id uuid default gen_random_uuid() primary key,
  nome text not null unique,
  pin text not null,
  ativo boolean not null default true,
  criado_em timestamptz not null default now(),
  ultimo_acesso timestamptz
);

alter table public.usuarios_launcher enable row level security;

drop policy if exists "acesso_total_launcher" on public.usuarios_launcher;
create policy "acesso_total_launcher"
  on public.usuarios_launcher
  for all
  to anon, authenticated
  using (true)
  with check (true);
