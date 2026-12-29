import type { NextConfig } from "next";
import { TracewayDebugIdsWebpackPlugin } from "@tracewayapp/bundler-plugin/webpack";

const nextConfig: NextConfig = {
  productionBrowserSourceMaps: true,
  webpack(config, { dev, isServer }) {
    if (!dev && !isServer) {
      config.plugins.push(new TracewayDebugIdsWebpackPlugin());
    }
    return config;
  },
};

export default nextConfig;
