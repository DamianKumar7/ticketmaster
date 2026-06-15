import { NextRequest, NextResponse } from "next/server";

const EVENT_SERVICE_URL = process.env.EVENT_SERVICE_INTERNAL_URL || "http://localhost:8081";

type Params = {
  params: Promise<{ path: string[] }>;
};

async function proxy(request: NextRequest, { params }: Params) {
  const { path } = await params;
  const target = new URL(`/${path.join("/")}`, EVENT_SERVICE_URL);
  target.search = request.nextUrl.search;

  const response = await fetch(target, {
    method: request.method,
    headers: {
      "Content-Type": request.headers.get("Content-Type") || "application/json"
    },
    body: request.method === "GET" || request.method === "HEAD" ? undefined : await request.text()
  });

  const body = await response.text();
  return new NextResponse(body, {
    status: response.status,
    headers: {
      "Content-Type": response.headers.get("Content-Type") || "application/json"
    }
  });
}

export const GET = proxy;
export const POST = proxy;
