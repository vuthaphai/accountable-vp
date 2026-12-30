import { test, expect } from "@playwright/test";

test("dashboard and navigation load", async ({ page }) => {
  await page.goto("/");
  await expect(page.getByText("Dashboard")).toBeVisible();
  await expect(page.getByText("Open pipeline")).toBeVisible();
});

test("organizations section loads sample data", async ({ page }) => {
  await page.goto("/organizations");
  await expect(page.getByText("Northstar Labs")).toBeVisible();
});
