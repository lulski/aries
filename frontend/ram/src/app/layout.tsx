import "@mantine/core/styles.css";

// ‼️ import dropzone styles after core package styles
import '@mantine/dropzone/styles.css';

import {
  ColorSchemeScript,
  mantineHtmlProps,
  MantineProvider,
  v8CssVariablesResolver,
} from "@mantine/core";
import React from "react";

import AriesLayout from "@/app/components/AriesLayout";
import TracewayRouteTracker from "@/app/components/TracewayRouteTracker";
import { ThemeProvider } from "./context/ThemeContext";
import { TracewayProvider } from "@tracewayapp/react";

export default function RootLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <html lang="en" {...mantineHtmlProps}>
      <head>
        <ColorSchemeScript defaultColorScheme="auto" />
      </head>
      <meta
        name="viewport"
        content="minimum-scale=1, initial-scale=1, width=device-width, user-scalable=no"
      />
      <body>
        <TracewayProvider
          token={process.env.NEXT_PUBLIC_TRACEWAY_TOKEN ?? ""}
          baseUrl={process.env.NEXT_PUBLIC_TRACEWAY_URL}
        >
          <TracewayRouteTracker />
          <MantineProvider
            defaultColorScheme="auto"
            cssVariablesResolver={v8CssVariablesResolver}
          >
            <ThemeProvider>
              <AriesLayout>{children}</AriesLayout>
            </ThemeProvider>
          </MantineProvider>
        </TracewayProvider>
      </body>
    </html>
  );
}
