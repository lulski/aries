import "@mantine/core/styles.css";

import {
  ColorSchemeScript,
  MantineProvider,
  v8CssVariablesResolver,
} from "@mantine/core";
import { AriesThemeSet, createAriesTheme } from "../src/app/theme";

export const parameters = {
  layout: "fullscreen",
  options: {
    showPanel: false,
    // storySort: (a, b) => a.title.localeCompare(b.title, undefined, { numeric: true }),
  },
  backgrounds: { disable: true },
};

export const globalTypes = {
  theme: {
    name: "Theme",
    description: "Mantine color scheme",
    defaultValue: "light",
    toolbar: {
      icon: "mirror",
      items: [
        { value: "light", title: "Light" },
        { value: "dark", title: "Dark" },
      ],
    },
  },
};

export const decorators = [
  (renderStory: any, context: any) => {
    const scheme = (context.globals.theme || "dark") as "light" | "dark";
    return (
      <MantineProvider
        theme={createAriesTheme(AriesThemeSet.colors[0])}
        forceColorScheme={scheme}
        cssVariablesResolver={v8CssVariablesResolver}
      >
        <ColorSchemeScript />
        {renderStory()}
      </MantineProvider>
    );
  },
];
