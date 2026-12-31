"use client";

import { useTracewayRoute } from "@tracewayapp/react";
import { useParams, usePathname } from "next/navigation";

export default function TracewayRouteTracker() {
  const pathname = usePathname();
  const params = useParams();

  useTracewayRoute(pathname, params);

  return null;
}
