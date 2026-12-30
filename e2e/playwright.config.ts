import { defineConfig } from "@playwright/test";

export default defineConfig({
  testDir: "./tests",
  use: {
    baseURL: "http://localhost:4200",
    trace: "retain-on-failure"
  },
  webServer: {
    command: "npm run dev",
    cwd: "..",
    url: "http://localhost:4200",
    reuseExistingServer: true,
    timeout: 120000
  }
});
