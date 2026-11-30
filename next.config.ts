import type { NextConfig } from "next";

const nextConfig: NextConfig = {
  reactStrictMode: true,
  allowedDevOrigins: ["*.vercel.run", "preview-check.vercel.run", "*.vercel.app"],
  devIndicators: false,
  outputFileTracingIncludes: {
    "/**/*": ["./data/**"],
  },
};

export default nextConfig;
