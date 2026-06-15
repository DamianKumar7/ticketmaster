import { NextRequest, NextResponse } from "next/server";

const EVENT_SERVICE_URL = process.env.EVENT_SERVICE_INTERNAL_URL || "http://localhost:8081";

export async function POST(request: NextRequest) {
  const response = await fetch(`${EVENT_SERVICE_URL}/graphql`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: await request.text()
  });

  const body = await response.text();
  return new NextResponse(body, {
    status: response.status,
    headers: {
      "Content-Type": response.headers.get("Content-Type") || "application/json"
    }
  });
}
