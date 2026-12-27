"use client";

import { useCallback, useEffect, useState } from "react";
import { ThemeSelect } from "./theme-select";

const API = "http://localhost:8080";

type Material = {
  id: number;
  name: string;
  category: string;
  supplier: string | null;
  thicknessMm: string | null;
  purchaseUnit: string;
  consumptionUnit: string;
  purchasePrice: string;
  currency: string;
};

const EMPTY_FORM = {
  name: "",
  category: "",
  supplier: "",
  thicknessMm: "",
  purchasePrice: "",
};

export default function Home() {
  const [materials, setMaterials] = useState<Material[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [form, setForm] = useState(EMPTY_FORM);
  const [saving, setSaving] = useState(false);

  const load = useCallback(() => {
    fetch(`${API}/api/materials`)
      .then((r) => (r.ok ? r.json() : Promise.reject(new Error(r.statusText))))
      .then(setMaterials)
      .catch(() => setError("Не удалось загрузить материалы (сервер недоступен?)"));
  }, []);

  useEffect(load, [load]);

  async function addMaterial(e: React.FormEvent) {
    e.preventDefault();
    setSaving(true);
    setError(null);
    try {
      const res = await fetch(`${API}/api/materials`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          name: form.name,
          category: form.category,
          supplier: form.supplier || null,
          thicknessMm: form.thicknessMm || null,
          purchaseUnit: "шт",
          consumptionUnit: "дм²",
          purchasePrice: form.purchasePrice,
          currency: "RUB",
        }),
      });
      if (!res.ok) throw new Error(await res.text());
      setForm(EMPTY_FORM);
      load();
    } catch (err) {
      setError(`Ошибка сохранения: ${err}`);
    } finally {
      setSaving(false);
    }
  }

  async function deleteMaterial(id: number) {
    await fetch(`${API}/api/materials/${id}`, { method: "DELETE" });
    load();
  }

  const field = "ui-field";

  return (
    <main className="mx-auto max-w-4xl p-8">
      <div className="mb-6 flex items-center justify-between gap-4">
        <h1 className="text-2xl font-bold">Corium — справочник материалов</h1>
        <ThemeSelect />
      </div>

      {error && (
        <div className="ui-error mb-4">{error}</div>
      )}

      <section className="mac-win" data-title="Новый материал">
        <form onSubmit={addMaterial} className="ui-panel mb-6 grid grid-cols-2 gap-3 p-4 md:grid-cols-5">
          <input
            className={field}
            placeholder="Название *"
            required
            value={form.name}
            onChange={(e) => setForm({ ...form, name: e.target.value })}
          />
          <input
            className={field}
            placeholder="Категория *"
            required
            value={form.category}
            onChange={(e) => setForm({ ...form, category: e.target.value })}
          />
          <input
            className={field}
            placeholder="Поставщик"
            value={form.supplier}
            onChange={(e) => setForm({ ...form, supplier: e.target.value })}
          />
          <input
            className={field}
            placeholder="Толщина, мм"
            inputMode="decimal"
            value={form.thicknessMm}
            onChange={(e) => setForm({ ...form, thicknessMm: e.target.value })}
          />
          <input
            className={field}
            placeholder="Цена закупки, ₽ *"
            required
            inputMode="decimal"
            value={form.purchasePrice}
            onChange={(e) => setForm({ ...form, purchasePrice: e.target.value })}
          />
          <button
            type="submit"
            disabled={saving}
            className="ui-btn col-span-2 md:col-span-5 md:w-fit"
          >
            {saving ? "Сохранение…" : "Добавить материал"}
          </button>
        </form>
      </section>

      <section className="mac-win" data-title="Справочник материалов">
        <table className="w-full text-left text-sm">
          <thead>
            <tr className="border-b ui-muted">
              <th className="py-2 pr-4">Название</th>
              <th className="py-2 pr-4">Категория</th>
              <th className="py-2 pr-4">Толщина</th>
              <th className="py-2 pr-4">Цена</th>
              <th className="py-2" />
            </tr>
          </thead>
          <tbody>
            {materials.map((m) => (
              <tr key={m.id} className="border-b last:border-0">
                <td className="py-2 pr-4 font-medium">{m.name}</td>
                <td className="py-2 pr-4">{m.category}</td>
                <td className="py-2 pr-4">{m.thicknessMm ? `${m.thicknessMm} мм` : "—"}</td>
                <td className="py-2 pr-4">
                  {m.purchasePrice} {m.currency} / {m.consumptionUnit}
                </td>
                <td className="py-2 text-right">
                  <button
                    onClick={() => deleteMaterial(m.id)}
                    className="ui-danger"
                  >
                    удалить
                  </button>
                </td>
              </tr>
            ))}
            {materials.length === 0 && (
              <tr>
                <td colSpan={5} className="py-6 text-center ui-muted">
                  Пока пусто — добавьте первый материал
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </section>
    </main>
  );
}