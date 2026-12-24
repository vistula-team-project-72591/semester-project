-- Supabase publishes tables through its own REST API.
-- RLS without policies closes that path: only this backend can read the data.
alter table project_tasks enable row level security;
