"use client";

import { useLayoutEffect } from "react";

const KEY = "theme";

export function ThemeToggle() {
  // React в dev-режиме (Strict Mode remount) сбрасывает атрибуты <html>;
  // переклеиваем сохранённую тему до отрисовки. В production — no-op.
  useLayoutEffect(() => {
    const theme = localStorage.getItem(KEY);
    if (theme) document.documentElement.setAttribute("data-theme", theme);
  }, []);

  function toggle() {
    const next =
      (localStorage.getItem(KEY) ?? "modern") === "modern" ? "jetbrains" : "modern";
    localStorage.setItem(KEY, next);
    document.documentElement.setAttribute("data-theme", next);
  }

  return (
    <button type="button" onClick={toggle} className="ui-btn theme-toggle">
      ТЕМА: <span className="t-modern">MODERN</span>
      <span className="t-jetbrains">JETBRAINS</span>
    </button>
  );
}