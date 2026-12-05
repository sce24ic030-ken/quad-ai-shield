export default function Home() {
  return (
    <main className="min-h-screen bg-[#0B1210] px-6 py-16 text-[#EFFBF6]">
      <div className="mx-auto flex max-w-2xl flex-col gap-6">
        <p className="text-xs font-semibold uppercase tracking-[0.25em] text-[#6DD5B8]">
          Quad AI Shield
        </p>
        <h1 className="text-4xl font-bold leading-tight sm:text-5xl">
          Fraud Shield API is running.
        </h1>
        <p className="text-lg leading-relaxed text-[#BFC9C4]">
          This server is the private Gemini proxy for the Android app. The API
          key stays here and is never bundled into the APK.
        </p>
        <div className="rounded-2xl border border-[#1E332C] bg-[#121C19] p-6">
          <p className="mb-3 text-sm font-semibold text-[#6DD5B8]">
            POST /api/analyze
          </p>
          <pre className="overflow-x-auto text-sm text-[#D6F5EA]">
            <code>{`{
  "text": "Paste a suspicious message..."
}`}</code>
          </pre>
        </div>
        <p className="text-sm text-[#BFC9C4]">
          The Android app falls back to its on-device rule engine if this
          service is unavailable.
        </p>
      </div>
    </main>
  );
}
