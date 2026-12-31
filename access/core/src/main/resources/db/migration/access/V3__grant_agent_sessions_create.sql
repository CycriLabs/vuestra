-- Every person may store sessions of AI agents, like creating projects. The role may already hold
-- the permission.
INSERT INTO role_permission (role_id, permission)
SELECT id, 'agent-sessions.create'
FROM role
WHERE code = 'member'
ON CONFLICT DO NOTHING;
