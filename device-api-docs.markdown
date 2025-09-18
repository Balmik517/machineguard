# Device Management API Documentation

This document provides details for testing the Device Management API endpoints. Each endpoint is described with its URL, HTTP method, request parameters, request body (if applicable), and expected responses.

Base URL: `http://localhost:8080/api/devices`

## Table of Contents
- [Device Management Endpoints](#device-management-endpoints)
- [IoT Hub Endpoints](#iot-hub-endpoints)
- [Blob Storage Endpoints](#blob-storage-endpoints)
- [Key Vault and Status Endpoints](#key-vault-and-status-endpoints)

## Device Management Endpoints

| Endpoint | Method | URL | Request Parameters/Body | Response |
|----------|--------|-----|-------------------------|----------|
| Register Device | POST | `/register` | **Body**: JSON object (`Device`) <br> Example: ```json<br>{ "deviceId": "DEV123", "name": "Sensor", "model": "X200", "location": "Factory A", "archived": false }<br>``` | **200 OK**: JSON object (`Device`) <br> Example: ```json<br>{ "id": "uuid", "deviceId": "DEV123", "name": "Sensor", ... }<br>``` <br> **500 Internal Server Error**: On failure |
| Get Device by ID | GET | `/{id}` | **Path**: `id` (UUID) <br> Example: `/550e8400-e29b-41d4-a716-446655440000` | **200 OK**: JSON object (`Device`) <br> **404 Not Found**: Text ("Device not found: {id}") |
| List All Devices | GET | `/` | None | **200 OK**: JSON array of `Device` objects <br> Example: ```json<br>[{ "id": "uuid", "deviceId": "DEV123", ... }]<br>``` |
| Update Device | PUT | `/{id}` | **Path**: `id` (UUID) <br> **Body**: JSON object (`Device`) <br> Example: `/550e8400-e29b-41d4-a716-446655440000` with body same as Register Device | **200 OK**: JSON object (`Device`) <br> **404 Not Found**: Text (error message) |
| Delete Device | DELETE | `/{id}` | **Path**: `id` (UUID) <br> Example: `/550e8400-e29b-41d4-a716-446655440000` | **200 OK**: Text ("Deleted device: {id}") <br> **404 Not Found**: Text ("Device not found: {id}") <br> **500 Internal Server Error**: Text ("Failed to delete from IoT Hub: {error}") |
| Archive Device | PUT | `/{id}/archive` | **Path**: `id` (UUID) <br> Example: `/550e8400-e29b-41d4-a716-446655440000/archive` | **200 OK**: Text ("Device archived: {id}") <br> **404 Not Found**: Text ("Device not found or failed to archive: {id}") |
| Reactivate Device | PUT | `/{id}/reactivate` | **Path**: `id` (UUID) <br> Example: `/550e8400-e29b-41d4-a716-446655440000/reactivate` | **200 OK**: Text ("Device reactivated: {id}") <br> **404 Not Found**: Text ("Device not found or failed to reactivate: {id}") |
| Get Archived Devices | GET | `/archived` | None | **200 OK**: JSON array of `Device` objects (archived) |
| Get Active Devices | GET | `/active` | None | **200 OK**: JSON array of `Device` objects (active) |
| Search Devices | GET | `/search` | **Query**: `keyword` (String) <br> Example: `/search?keyword=Sensor` | **200 OK**: JSON array of `Device` objects |
| Get Devices by IDs | GET | `/by-ids` | **Query**: `ids` (List<UUID>) <br> Example: `/by-ids?ids=550e8400-e29b-41d4-a716-446655440000,550e8400-e29b-41d4-a716-446655440001` | **200 OK**: JSON array of `Device` objects <br> **404 Not Found**: Empty JSON array (`[]`) |
| Get Devices by Device IDs | GET | `/by-device-ids` | **Query**: `deviceIds` (List<String>) <br> Example: `/by-device-ids?deviceIds=DEV123,DEV124` | **200 OK**: JSON array of `Device` objects <br> **404 Not Found**: Empty JSON array (`[]`) |
| Get Device by ID and Archived Status | GET | `/{id}/archived` | **Path**: `id` (UUID) <br> **Query**: `archived` (Boolean) <br> Example: `/550e8400-e29b-41d4-a716-446655440000/archived?archived=true` | **200 OK**: JSON object (`Device`) <br> **404 Not Found**: Text ("Device not found: {id}") |
| Check Device Active | GET | `/{id}/active` | **Path**: `id` (UUID) <br> Example: `/550e8400-e29b-41d4-a716-446655440000/active` | **200 OK**: Boolean (`true`/`false`) |
| Get Devices by Criteria | GET | `/by-criteria` | **Query**: `criteria` (Map<String, Object>) <br> Example: `/by-criteria?model=X200&location=Factory A` | **200 OK**: JSON array of `Device` objects <br> **404 Not Found**: Empty JSON array (`[]`) |
| Bulk Register Devices | POST | `/bulk-register` | **Body**: JSON array of `Device` objects <br> Example: ```json<br>[{ "deviceId": "DEV123", "name": "Sensor", ... }, { "deviceId": "DEV124", ... }]<br>``` | **200 OK**: JSON array of registered `Device` objects |
| Simulate Device Telemetry | POST | `/{id}/simulate` | **Path**: `id` (UUID) <br> Example: `/550e8400-e29b-41d4-a716-446655440000/simulate` | **200 OK**: JSON object <br> Example: ```json<br>{ "deviceId": "DEV123", "temperature": 25.5, "vibration": 2.3, "timestamp": "2025-07-30T11:48:00Z" }<br>``` <br> **404 Not Found**: Text ("Device not found: {id}") |

## IoT Hub Endpoints

| Endpoint | Method | URL | Request Parameters/Body | Response |
|----------|--------|-----|-------------------------|----------|
| Register Device in IoT Hub | POST | `/{id}/iothub/register` | **Path**: `id` (UUID) <br> Example: `/550e8400-e29b-41d4-a716-446655440000/iothub/register` | **200 OK**: JSON object (IoT Hub Device) <br> **404 Not Found**: Text ("Device not found: {id}") <br> **500 Internal Server Error**: Text ("IoT registration failed: {error}") |
| Get Device from IoT Hub | GET | `/{id}/iothub` | **Path**: `id` (UUID) <br> Example: `/550e8400-e29b-41d4-a716-446655440000/iothub` | **200 OK**: JSON object (IoT Hub Device) <br> **404 Not Found**: Text ("Device not found: {id}") <br> **500 Internal Server Error**: Text ("IoT fetch failed: {error}") |
| Delete Device from IoT Hub | DELETE | `/{id}/iothub` | **Path**: `id` (UUID) <br> Example: `/550e8400-e29b-41d4-a716-446655440000/iothub` | **200 OK**: Text ("Deleted from IoT Hub: {deviceId}") <br> **404 Not Found**: Text ("Device not found: {id}") <br> **500 Internal Server Error**: Text ("IoT deletion failed: {error}") |

## Blob Storage Endpoints

| Endpoint | Method | URL | Request Parameters/Body | Response |
|----------|--------|-----|-------------------------|----------|
| Upload Blob | POST | `/{id}/blob/upload` | **Path**: `id` (UUID) <br> **Body**: Multipart form-data with `container` (String), `blobName` (String), `file` (MultipartFile) <br> Example: `/550e8400-e29b-41d4-a716-446655440000/blob/upload` with `container=docs`, `blobName=device-manual.pdf`, file content | **200 OK**: Text ("Blob uploaded: {blobName}") <br> **404 Not Found**: Text ("Device not found: {id}") <br> **500 Internal Server Error**: Text ("Blob upload failed: {error}") |
| Download Blob | GET | `/{id}/blob/download` | **Path**: `id` (UUID) <br> **Query**: `container` (String), `blobName` (String) <br> Example: `/550e8400-e29b-41d4-a716-446655440000/blob/download?container=docs&blobName=device-manual.pdf` | **200 OK**: Binary file (application/octet-stream) <br> Headers: `Content-Disposition: attachment; filename="{blobName}"` <br> **404 Not Found**: Text ("Device not found: {id}") <br> **500 Internal Server Error**: Text ("Blob download failed: {error}") |
| Delete Blob | DELETE | `/{id}/blob` | **Path**: `id` (UUID) <br> **Query**: `container` (String), `blobName` (String) <br> Example: `/550e8400-e29b-41d4-a716-446655440000/blob?container=docs&blobName=device-manual.pdf` | **200 OK**: Text ("Blob deleted: {blobName}") <br> **404 Not Found**: Text ("Device not found: {id}") |
| Upload Device Image | POST | `/{id}/image/upload` | **Path**: `id` (UUID) <br> **Body**: Multipart form-data with `file` (MultipartFile) <br> Example: `/550e8400-e29b-41d4-a716-446655440000/image/upload` with image file | **200 OK**: JSON object <br> Example: ```json<br>{ "imageUrl": "https://.../device-image.jpg" }<br>``` <br> **404 Not Found**: Text ("Device not found: {id}") <br> **500 Internal Server Error**: Text ("Image upload failed: {error}") |
| Download Device Image | GET | `/{id}/image/download` | **Path**: `id` (UUID) <br> Example: `/550e8400-e29b-41d4-a716-446655440000/image/download` | **200 OK**: Binary file (image/jpeg) <br> Headers: `Content-Disposition: attachment; filename="device-image-{id}.jpg"` <br> **404 Not Found**: Text ("Device not found: {id}" or "No image found for device: {id}") <br> **500 Internal Server Error**: Text ("Image download failed: {error}") |
| Delete Device Image | DELETE | `/{id}/image` | **Path**: `id` (UUID) <br> Example: `/550e8400-e29b-41d4-a716-446655440000/image` | **200 OK**: Text ("Device image deleted successfully for device ID: {id}") <br> **404 Not Found**: Text ("Device not found: {id}") <br> **500 Internal Server Error**: Text ("Image deletion failed: {error}") |

## Key Vault and Status Endpoints

| Endpoint | Method | URL | Request Parameters/Body | Response |
|----------|--------|-----|-------------------------|----------|
| Get Secret | GET | `/secrets/{name}` | **Path**: `name` (String) <br> Example: `/secrets/db-password` | **200 OK**: JSON object <br> Example: ```json<br>{ "secretName": "db-password", "value": "secret-value" }<br>``` <br> **500 Internal Server Error**: Text ("Secret fetch failed: {error}") |
| Application Status | GET | `/status` | None | **200 OK**: JSON object <br> Example: ```json<br>{ "app": "MachineGuard", "timestamp": "2025-07-30T11:48:00Z", "deviceCount": 10 }<br>``` |
| Export Devices to CSV | GET | `/export/csv` | None | **200 OK**: Text (CSV content) <br> Headers: `Content-Disposition: attachment; filename=devices.csv`, `Content-Type: text/plain` <br> Example: ```csv<br>id,deviceId,name,model,location,archived<br>550e8400-e29b-41d4-a716-446655440000,DEV123,Sensor,X200,Factory A,false<br>``` |
| Stats by Location | GET | `/stats/location` | None | **200 OK**: JSON object <br> Example: ```json<br>{ "Factory A": 5, "Factory B": 3 }<br>``` |

## Testing Instructions
1. Use tools like Postman, cURL, or Swagger UI to test the endpoints.
2. Ensure the application is running on `http://localhost:8080`.
3. For file upload endpoints (`/blob/upload`, `/image/upload`), use multipart form-data with appropriate file content.
4. For JSON requests, set the `Content-Type` header to `application/json`.
5. For file downloads, verify the response headers for correct `Content-Disposition` and `Content-Type`.
6. UUIDs must be in the format `550e8400-e29b-41d4-a716-446655440000`.
7. For IoT Hub endpoints, ensure the IoT Hub service is properly configured.
8. For blob storage endpoints, provide valid `container` and `blobName` values.

## Device Schema
```json
{
  "id": "UUID",
  "deviceId": "String",
  "name": "String",
  "model": "String",
  "location": "String",
  "archived": "Boolean"
}
```

## Telemetry Schema
```json
{
  "id": "UUID",
  "device": { "id": "UUID", "deviceId": "String", ... },
  "timestamp": "String (ISO 8601)",
  "temperature": "Number",
  "vibration": "Number"
}
```