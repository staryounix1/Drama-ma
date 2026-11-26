import type { NextConfig } from "next";

const nextConfig: NextConfig = {
  reactStrictMode: true,
  allowedDevOrigins: ["*.vercel.run", "preview-check.vercel.run"],
  devIndicators: false,
};

export default nextConfig;
