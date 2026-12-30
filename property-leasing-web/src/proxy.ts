import { NextResponse } from "next/server";
import type { NextRequest } from "next/server";

/**
 * Route guard: no session cookie means no dashboard. This is a convenience only.
 * The API checks the token and the permissions on every call.
 */
export function proxy(request: NextRequest) {
  const hasSession = request.cookies.has("leasing_token");
  const { pathname } = request.nextUrl;
  if (!hasSession && pathname !== "/login") {
    const url = new URL("/login", request.url);
    return NextResponse.redirect(url);
  }
  return NextResponse.next();
}

export const config = {
  matcher: ["/((?!_next/static|_next/image|favicon.ico|.*\\.(?:svg|png|jpg|jpeg|ico|webp)$).*)"],
};
