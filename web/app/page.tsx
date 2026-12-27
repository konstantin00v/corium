"use client";

import { useEffect, useState } from "react";

const API = "http://localhost:8080";

type Status = "loading" | "ok" | "fail";

function StatusCard({ title, status }: { title: string; status: Status }) {
  const color =
    status === "ok" ? "text-green-600" : status === "fail" ? "text-red-600" : "text-gray-400";
  const label = status === "ok" ? "ok" : status === "fail" ? "недоступен" : "…";
  return (
    <div className="rounded-lg border p-4">
      <div className="text-sm text-gray-500">{title}</div>
      <div className={`text-xl font-semibold ${color}`}>{label}</div>
    </div>
  );
}

export default function Home() {
  const [server, setServer] = useState<Status>("loading");
  const [db, setDb] = useState<Status>("loading");

  useEffect(() => {
    fetch(`${API}/health`)
      .then((r) => setServer(r.ok ? "ok" : "fail"))
      .catch(() => setServer("fail"));
    fetch(`${API}/health/db`)
      .then((r) => r.text())
      .then((t) => setDb(t.trim() === "db ok" ? "ok" : "fail"))
      .catch(() => setDb("fail"));
  }, []);

  return (
    <main className="mx-auto max-w-2xl p-8">
      <h1 className="mb-6 text-2xl font-bold">Corium</h1>
      <div className="grid grid-cols-2 gap-4">
        <StatusCard title="Сервер (Ktor :8080)" status={server} />
        <StatusCard title="PostgreSQL (Docker)" status={db} />
      </div>
    </main>
  );
}