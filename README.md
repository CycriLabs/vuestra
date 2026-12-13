# Vuestra

__Vuestra__ is the working name for an enterprise administration and management platform that brings
core business functions into one unified application.

The name is inspired by the idea of a focused view on everything an organization needs to operate,
combined with the concept of an orchestra: many different parts working together in a coordinated
way. It also carries a subtle Spanish meaning, where vuestra can be understood as “your” or “yours”,
reinforcing the idea of a platform that belongs to and adapts to the organization using it.

The platform vision is to provide one integrated workspace for project management, HR, CRM, ERP,
accounting, service desk processes, and other administrative workflows. Instead of separating
business operations across many disconnected tools, Vuestra aims to offer a unified, structured, and
extensible view of the entire organization.

## Running the application

The application needs Postgres and Keycloak. Start both with
[vuestra-platform](https://github.com/CycriLabs/vuestra-platform), which creates the `vuestra`
database and the `vuestra` realm:

```bash
./setup.sh --keycloak-configure
```

Then create `platform-app/.env` with the connection to both:

```properties
DATASOURCE_JDBC_URL=jdbc:postgresql://localhost:5432
QUARKUS_OIDC_AUTH_SERVER_URL=http://localhost:8080/realms/vuestra
QUARKUS_OIDC_CREDENTIALS_SECRET=<secret of the vuestra client>
```

Keycloak generates the secret of the `vuestra` client; copy it from the admin console under
Clients → vuestra → Credentials.

For more details on the local setup, head over to the
[Docs](https://github.com/CycriLabs/vuestra-docs/blob/main/development.md).

### All-in-one

The application starts on port 3333:

```bash
mvn -pl platform-app -am quarkus:dev
```

Database data is kept across restarts. To drop all domain schemas and re-create them from the
migrations and dev seed data, additionally activate the `reset` profile:

```bash
mvn -pl platform-app -am quarkus:dev -Dquarkus.profile=dev,reset
```

## License

Vuestra is licensed under the [GNU Affero General Public License v3.0](LICENSE) (AGPL-3.0-only).

You are free to use, modify, and distribute Vuestra. If you distribute a modified version, or let
users interact with it over a network, you must make the complete source code of your version
available under the same license. Improvements are welcome back in this repository, see
[Contributing](.github/CONTRIBUTING.md).
