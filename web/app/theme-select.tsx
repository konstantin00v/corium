"use client";

import { useLayoutEffect, useRef } from "react";

const KEY = "theme";

export function ThemeSelect() {
  const ref = useRef<HTMLSelectElement>(null);

  // Инлайн-скрипт в layout.tsx уже поставил тему на <html> до отрисовки;
  // синхронизируем значение селекта с ней — useLayoutEffect отрабатывает
  // до paint, поэтому неверной подписи пользователь не увидит.
  useLayoutEffect(() => {
    const el = ref.current;
    if (el) el.value = document.documentElement.getAttribute("data-theme") ?? "modern";
  }, []);

  function apply(theme: string) {
    localStorage.setItem(KEY, theme);
    document.documentElement.setAttribute("data-theme", theme);
  }

  return (
    <select
      ref={ref}
      className="ui-select"
      aria-label="Тема оформления"
      onChange={(e) => apply(e.target.value)}
    >
      <option value="modern">Modern</option>
      <option value="jetbrains">JetBrains</option>
      <option value="retro">Ретро</option>
    </select>
  );
}