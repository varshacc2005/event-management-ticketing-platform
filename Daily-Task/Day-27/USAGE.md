# Day 27 — Usage Guide

```powershell
# Query params & JSON content negotiation
curl -i -H "Accept: application/json" "http://localhost:8080/api/catalog/events?city=Bangalore&minPrice=500"

# Path variable
curl -i -H "Accept: application/json" "http://localhost:8080/api/catalog/events/1"
```
