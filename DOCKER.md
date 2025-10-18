# Docker Setup for Payroll Notification System

## Quick Start

### Development Environment

1. **Start the development environment:**
   ```bash
   docker-compose up -d
   ```

2. **View logs:**
   ```bash
   docker-compose logs -f payroll-api
   ```

3. **Access the application:**
   - API: http://localhost:3000
   - MailHog Web UI: http://localhost:8025

4. **Stop the environment:**
   ```bash
   docker-compose down
   ```

### Production Environment

1. **Copy environment file:**
   ```bash
   cp .env.example .env
   # Edit .env with your production values
   ```

2. **Start production environment:**
   ```bash
   docker-compose -f docker-compose.prod.yml up -d
   ```

## Configuration

### Company Logos

Place company logo files in the `./logos/` directory (in your project root):

1. **File naming**: Use exact company name (case-insensitive)
   - `./logos/test company inc.png`
   - `./logos/acme corp.jpg`
   - `./logos/abc solutions.png`

2. **Supported formats**: PNG, JPG, JPEG
3. **Recommended size**: 200x100 pixels
4. **Auto-detection**: Logos are automatically included in PDF paystubs
5. **Docker**: The `./logos/` directory is mounted as a volume, so no rebuild needed

### Environment Variables

| Variable | Description | Default (Dev) | Required |
|----------|-------------|---------------|----------|
| `PAYROLL_USERNAME` | API authentication username | admin | Yes |
| `PAYROLL_PASSWORD` | API authentication password | secret123 | Yes |
| `SMTP_HOST` | SMTP server hostname | mailhog (dev) | Yes |
| `SMTP_PORT` | SMTP server port | 1025 (dev) | Yes |
| `SMTP_USERNAME` | SMTP authentication username | - | No |
| `SMTP_PASSWORD` | SMTP authentication password | - | No |

### Development Features

- **MailHog**: Email testing server with web UI at http://localhost:8025
- **Hot Reload**: Application restarts automatically on code changes
- **Debug Logging**: Enhanced logging for development
- **Health Checks**: Built-in health monitoring
- **Company Logos**: Place logo files in `./logos/` directory for automatic PDF inclusion

### Production Features

- **Resource Limits**: Memory and CPU constraints
- **Restart Policy**: Always restart on failure
- **Security**: Non-root user execution
- **Health Monitoring**: Automated health checks

## Building

### Build Docker Image
```bash
docker build -t payroll-notification-system .
```

### Build with specific tag
```bash
docker build -t payroll-notification-system:1.0.0 .
```

## Troubleshooting

### Common Issues

1. **Port already in use:**
   ```bash
   # Check what's using port 3000
   lsof -i :3000
   # Or change the port in docker-compose.yml
   ```

2. **Permission denied:**
   ```bash
   # Make sure gradlew is executable
   chmod +x gradlew
   ```

3. **Out of memory:**
   ```bash
   # Increase Docker memory limit or adjust JAVA_OPTS
   ```

### Logs and Debugging

```bash
# View application logs
docker-compose logs payroll-api

# View all service logs
docker-compose logs

# Follow logs in real-time
docker-compose logs -f

# Execute commands in running container
docker-compose exec payroll-api bash
```

### Cleanup

```bash
# Remove containers and networks
docker-compose down

# Remove containers, networks, and volumes
docker-compose down -v

# Remove everything including images
docker-compose down -v --rmi all
```

## Health Checks

The application includes health checks accessible at:
- http://localhost:3000/actuator/health

Docker will automatically restart the container if health checks fail.