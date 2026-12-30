# Frontend

## Structure

```text
src/
├── app/
│   ├── core/          # Cross-cutting services, configuration and layout
│   ├── shared/        # Reusable components, directives and pipes
│   ├── features/      # Dashboard and CRM feature areas
│   ├── app.config.ts
│   ├── app.routes.ts
│   └── app.ts
├── styles.scss
└── main.ts
```

The current page components are under `src/app/pages/`. As features grow, move them under `src/app/features/<feature-name>/`.

## Angular Conventions

- Use standalone components.
- Keep API access in injectable services.
- Keep HTTP, route and global providers in `app.config.ts`.
- Keep feature models and forms with their feature.
- Put reusable UI components, dialogs and pipes in `shared/`.
- Put shell, navigation and application-wide API configuration in `core/`.
- Use lazy-loaded routes for feature areas when startup size becomes material.
- Place Vitest unit tests beside or near the tested code.

## Development

```bash
npm run start
```

The Angular development server listens on port `4200`.

## Build

```bash
npm run build
npm test
```

## Docker Build

The frontend Docker image:

1. Builds Angular with Node.js.
2. Copies the compiled browser output to Nginx.
3. Serves Angular routes through `index.html`.
4. Proxies `/api` requests to the Spring backend.
