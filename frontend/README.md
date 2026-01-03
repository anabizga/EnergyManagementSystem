# Next.js Frontend – Energy Management System

This is the **Next.js frontend** for the Energy Management System application.
It provides the user interface for authentication, dashboard management, device control, user administration, energy consumption visualization, AI driven customer support chat and client-admin chat,.
The frontend communicates with backend microservices (Authorization, UserInfo, and Device Management) through a **Traefik reverse proxy**, using REST APIs under the `/api/*` routes.

---

## Prerequisites

Before running the frontend, ensure you have:

* **Node.js 20+** – required for local development and Docker builds
* **Docker** and **Docker Compose** – for containerized execution
* **Backend microservices running** (Authorization, UserInfo, Device Management)
* Optional: **Postman** for testing backend endpoints

---

## Project Structure

```
frontend/
├── app/
│   ├── context/
│   │   └── UserContext.js           # Global state for user authentication and role
│   ├── dashboard/
│   │   ├── account/page.js          # Account info and profile management
│   │   ├── chat/page.js             # AI driven customer support chat
│   │   ├── chat-administration
│   │   │   ├── admin/page.js        # Admin view for admin-client chat
│   │   │   └── client/page.js       # Client view for admin-client chat
│   │   ├── devices
│   │   │   ├── page.js              # Device management interface
│   │   │   └── consumption/page.js  # Energy consumption for user's devices
│   │   ├── users/page.js            # User management for admin/manager roles
│   │   ├── layout.js                # Dashboard layout and navigation
│   │   └── page.js                  # Dashboard overview
│   ├── login/page.js                # Login page
│   ├── providers/Provider.js        # Context provider wrapper
│   ├── utils/
│   │   ├── api/
│   │   │   ├── auth.js              # Authentication API (login/register/validate JWT)
│   │   │   ├── devices.js           # Device-related API calls
│   │   │   ├── users.js             # User-related API calls
│   │   │   ├── consumption.js       # Consumption-related API calls
│   │   │   └── fetcher.js           # Base fetch utility with auth headers
│   ├── favicon.ico
│   ├── globals.css
│   ├── layout.js                    # Global app layout
│   └── page.js                      # Landing page 
├── components/
│   └── ui/       
│       ├── AdminDevicesSection.js     
│       ├── ChatBox.js       
│       ├── ChatClient.js       
│       ├── ChatMessage.js       
│       ├── Hooks.js         
│       ├── ClientDevicesSection.js   
│       └── SideBar.js   
├── .gitignore
├── eslint.config.mjs  
├── jsconfig.mjs           
├── next.config.mjs                  # Next.js configuration file
├── package.json
├── package-lock.json
├── postcss.config.mjs  
├── Dockerfile
└── .env.local                       # Environment variables for Docker build
```

---

## Environment Variables

The application uses the following environment variables:

```
NEXT_PUBLIC_API_URL=http://localhost/api
NODE_ENV=production
```

> When running in Docker, `NEXT_PUBLIC_API_URL` should point to `http://localhost/api`,
> where Traefik routes requests to the proper backend microservices.

---

## Dockerfile Overview

The Dockerfile uses a **two-stage build process** for optimization.

### Stage 1 – Builder

```dockerfile
FROM node:20-alpine AS builder
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY .env.local .env.production
COPY . .
RUN npm run build
```

Compiles and builds the production-ready Next.js application.

### Stage 2 – Runner

```dockerfile
FROM node:20-alpine AS runner
WORKDIR /app
ENV NODE_ENV=production
ENV PORT=3000
COPY --from=builder /app/.next ./.next
COPY --from=builder /app/public ./public
COPY --from=builder /app/node_modules ./node_modules
COPY --from=builder /app/next.config.mjs ./next.config.mjs
EXPOSE 3000
CMD ["npm", "run", "start"]
```

Runs the app in production mode on port **3000**.

---

## docker-compose.yml Integration

```yaml
frontend:
  build:
    context: ./frontend
    dockerfile: ./Dockerfile
  image: next-frontend
  container_name: next-frontend
  restart: always
  ports:
    - "3000:3000"
  networks:
    - demo_net
  depends_on:
    - traefik
    - authorization-service
    - userinfo-management-microservice
    - device-management-microservice
```

---

## How to Run

### Local Development

```bash
npm install
npm run dev
```

App runs at: **[http://localhost:3000](http://localhost:3000)**

### Docker

```bash
docker build -t frontend .
docker run -p 3000:3000 frontend
```

App runs at: **[http://localhost:3000](http://localhost:3000)**

---