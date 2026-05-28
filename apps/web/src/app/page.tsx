"use client";

import { useEffect, useMemo, useRef, useState } from "react";
import { Activity, Delete, Equal, FunctionSquare, History, RotateCcw, Sigma } from "lucide-react";

import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { cn } from "@/lib/utils";

type Mode = "STANDARD" | "SCIENTIFIC" | "GRAPHING";
type AngleUnit = "RAD" | "DEG";

type CalculationResponse = {
  id: number;
  expression: string;
  result: string;
  mode: Mode;
  angleUnit: AngleUnit;
  createdAt: string;
};

type GraphPoint = {
  x: number;
  y: number | null;
};

const standardKeys = ["7", "8", "9", "/", "4", "5", "6", "*", "1", "2", "3", "-", "0", ".", "^", "+"];
const scientificKeys = ["sin(", "cos(", "tan(", "sqrt(", "log(", "ln(", "abs(", "pi", "e", "!", "(", ")"];

export default function CalculatorPage() {
  const [mode, setMode] = useState<Mode>("STANDARD");
  const [angleUnit, setAngleUnit] = useState<AngleUnit>("RAD");
  const [expression, setExpression] = useState("2+2");
  const [result, setResult] = useState("");
  const [history, setHistory] = useState<CalculationResponse[]>([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [graphPoints, setGraphPoints] = useState<GraphPoint[]>([]);
  const [minX, setMinX] = useState("-10");
  const [maxX, setMaxX] = useState("10");
  const canvasRef = useRef<HTMLCanvasElement>(null);

  const visibleKeys = useMemo(
    () => (mode === "STANDARD" ? standardKeys : [...scientificKeys, ...standardKeys]),
    [mode],
  );

  useEffect(() => {
    void loadHistory();
  }, []);

  useEffect(() => {
    drawGraph(canvasRef.current, graphPoints);
  }, [graphPoints]);

  async function loadHistory() {
    const response = await fetch("/api/history");
    if (response.ok) {
      setHistory(await response.json());
    }
  }

  async function calculate() {
    setLoading(true);
    setError("");
    try {
      const response = await fetch("/api/calculate", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ expression, mode, angleUnit }),
      });
      const data = await response.json();
      if (!response.ok) {
        throw new Error(data.message ?? "Calculation failed");
      }
      setResult(data.result);
      await loadHistory();
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "Calculation failed");
    } finally {
      setLoading(false);
    }
  }

  async function graph() {
    setLoading(true);
    setError("");
    try {
      const response = await fetch("/api/graph", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          expression,
          minX: Number(minX),
          maxX: Number(maxX),
          samples: 320,
          angleUnit,
        }),
      });
      const data = await response.json();
      if (!response.ok) {
        throw new Error(data.message ?? "Graphing failed");
      }
      setGraphPoints(data.points);
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "Graphing failed");
    } finally {
      setLoading(false);
    }
  }

  async function clearHistory() {
    await fetch("/api/history", { method: "DELETE" });
    setHistory([]);
  }

  function append(value: string) {
    setExpression((current) => `${current}${value}`);
  }

  function backspace() {
    setExpression((current) => current.slice(0, -1));
  }

  function reset() {
    setExpression("");
    setResult("");
    setError("");
    setGraphPoints([]);
  }

  return (
    <main className="min-h-screen">
      <section className="border-b bg-card">
        <div className="mx-auto flex max-w-7xl flex-col gap-4 px-4 py-5 md:flex-row md:items-center md:justify-between">
          <div>
            <h1 className="text-2xl font-semibold tracking-normal">Scientific Calculator</h1>
            <p className="mt-1 text-sm text-muted-foreground">Standard arithmetic, scientific functions, graphing, and local history.</p>
          </div>
          <div className="flex flex-wrap gap-2">
            {(["STANDARD", "SCIENTIFIC", "GRAPHING"] as Mode[]).map((item) => (
              <Button
                key={item}
                variant={mode === item ? "default" : "outline"}
                onClick={() => setMode(item)}
                className="min-w-28"
              >
                {item === "STANDARD" && <Equal className="h-4 w-4" />}
                {item === "SCIENTIFIC" && <Sigma className="h-4 w-4" />}
                {item === "GRAPHING" && <Activity className="h-4 w-4" />}
                {titleCase(item)}
              </Button>
            ))}
          </div>
        </div>
      </section>

      <section className="mx-auto grid max-w-7xl gap-4 px-4 py-4 lg:grid-cols-[minmax(0,1fr)_340px]">
        <div className="grid gap-4 xl:grid-cols-[420px_minmax(0,1fr)]">
          <div className="rounded-lg border bg-card p-4 shadow-sm">
            <div className="flex items-center justify-between gap-3">
              <div className="flex rounded-md border bg-muted p-1">
                {(["RAD", "DEG"] as AngleUnit[]).map((unit) => (
                  <Button
                    key={unit}
                    variant={angleUnit === unit ? "default" : "ghost"}
                    size="default"
                    className="h-8 px-3"
                    onClick={() => setAngleUnit(unit)}
                  >
                    {unit}
                  </Button>
                ))}
              </div>
              <Button variant="outline" size="icon" onClick={backspace} title="Delete last character">
                <Delete className="h-4 w-4" />
              </Button>
            </div>

            <div className="mt-4 grid gap-3">
              <Input
                value={expression}
                onChange={(event) => setExpression(event.target.value)}
                className="h-14 text-right text-2xl"
                placeholder={mode === "GRAPHING" ? "sin(x)" : "2+2"}
              />
              <div className="min-h-14 rounded-md border bg-muted px-3 py-2 text-right">
                <div className="text-xs uppercase text-muted-foreground">Result</div>
                <div className="break-words text-2xl font-semibold">{result || "0"}</div>
              </div>
              {error && <div className="rounded-md border border-destructive/40 bg-red-50 px-3 py-2 text-sm text-destructive">{error}</div>}
            </div>

            <div className="mt-4 grid grid-cols-4 gap-2">
              {visibleKeys.map((key) => (
                <Button
                  key={key}
                  variant={scientificKeys.includes(key) ? "secondary" : "outline"}
                  className="h-12"
                  onClick={() => append(key)}
                >
                  {key}
                </Button>
              ))}
            </div>

            <div className="mt-4 grid grid-cols-[1fr_1fr] gap-2">
              <Button variant="outline" onClick={reset}>
                <RotateCcw className="h-4 w-4" />
                Clear
              </Button>
              <Button onClick={mode === "GRAPHING" ? graph : calculate} disabled={loading}>
                {mode === "GRAPHING" ? <FunctionSquare className="h-4 w-4" /> : <Equal className="h-4 w-4" />}
                {mode === "GRAPHING" ? "Graph" : "Calculate"}
              </Button>
            </div>
          </div>

          <div className="rounded-lg border bg-card p-4 shadow-sm">
            <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
              <div>
                <h2 className="text-lg font-semibold">Graphing</h2>
                <p className="text-sm text-muted-foreground">Use `x` as the graph variable.</p>
              </div>
              <div className="grid grid-cols-2 gap-2 sm:w-48">
                <Input value={minX} onChange={(event) => setMinX(event.target.value)} aria-label="Minimum x" />
                <Input value={maxX} onChange={(event) => setMaxX(event.target.value)} aria-label="Maximum x" />
              </div>
            </div>
            <div className="mt-4 aspect-[4/3] w-full overflow-hidden rounded-md border bg-white">
              <canvas ref={canvasRef} className="h-full w-full" width={960} height={720} />
            </div>
          </div>
        </div>

        <aside className="rounded-lg border bg-card p-4 shadow-sm">
          <div className="flex items-center justify-between gap-3">
            <h2 className="flex items-center gap-2 text-lg font-semibold">
              <History className="h-5 w-5" />
              History
            </h2>
            <Button variant="ghost" size="icon" onClick={clearHistory} title="Clear history">
              <RotateCcw className="h-4 w-4" />
            </Button>
          </div>
          <div className="mt-4 grid gap-2">
            {history.length === 0 && <div className="rounded-md border border-dashed p-4 text-sm text-muted-foreground">No calculations yet.</div>}
            {history.map((item) => (
              <button
                key={item.id}
                className={cn(
                  "rounded-md border bg-background p-3 text-left transition-colors hover:bg-accent",
                  item.mode === mode && "border-primary/50",
                )}
                onClick={() => {
                  setExpression(item.expression);
                  setResult(item.result);
                  setMode(item.mode);
                  setAngleUnit(item.angleUnit);
                }}
              >
                <div className="flex items-center justify-between gap-3 text-xs text-muted-foreground">
                  <span>{titleCase(item.mode)}</span>
                  <span>{new Date(item.createdAt).toLocaleTimeString()}</span>
                </div>
                <div className="mt-1 break-words text-sm">{item.expression}</div>
                <div className="mt-1 break-words font-semibold">= {item.result}</div>
              </button>
            ))}
          </div>
        </aside>
      </section>
    </main>
  );
}

function drawGraph(canvas: HTMLCanvasElement | null, points: GraphPoint[]) {
  if (!canvas) {
    return;
  }
  const context = canvas.getContext("2d");
  if (!context) {
    return;
  }
  const width = canvas.width;
  const height = canvas.height;
  context.clearRect(0, 0, width, height);
  context.fillStyle = "#ffffff";
  context.fillRect(0, 0, width, height);

  const valid = points.filter((point): point is { x: number; y: number } => point.y !== null && Number.isFinite(point.y));
  if (valid.length < 2) {
    context.fillStyle = "#64748b";
    context.font = "24px Arial";
    context.fillText("Graph output appears here", 32, 56);
    return;
  }

  const minX = Math.min(...valid.map((point) => point.x));
  const maxX = Math.max(...valid.map((point) => point.x));
  const minY = Math.min(...valid.map((point) => point.y));
  const maxY = Math.max(...valid.map((point) => point.y));
  const yPadding = Math.max((maxY - minY) * 0.12, 1);
  const lowY = minY - yPadding;
  const highY = maxY + yPadding;
  const scaleX = (x: number) => ((x - minX) / (maxX - minX)) * width;
  const scaleY = (y: number) => height - ((y - lowY) / (highY - lowY)) * height;

  context.strokeStyle = "#e5e7eb";
  context.lineWidth = 1;
  for (let index = 0; index <= 10; index++) {
    const x = (width / 10) * index;
    const y = (height / 10) * index;
    context.beginPath();
    context.moveTo(x, 0);
    context.lineTo(x, height);
    context.moveTo(0, y);
    context.lineTo(width, y);
    context.stroke();
  }

  context.strokeStyle = "#94a3b8";
  context.lineWidth = 2;
  if (minX <= 0 && maxX >= 0) {
    const zeroX = scaleX(0);
    context.beginPath();
    context.moveTo(zeroX, 0);
    context.lineTo(zeroX, height);
    context.stroke();
  }
  if (lowY <= 0 && highY >= 0) {
    const zeroY = scaleY(0);
    context.beginPath();
    context.moveTo(0, zeroY);
    context.lineTo(width, zeroY);
    context.stroke();
  }

  context.strokeStyle = "#0f766e";
  context.lineWidth = 4;
  context.beginPath();
  valid.forEach((point, index) => {
    const x = scaleX(point.x);
    const y = scaleY(point.y);
    if (index === 0) {
      context.moveTo(x, y);
    } else {
      context.lineTo(x, y);
    }
  });
  context.stroke();
}

function titleCase(value: string) {
  return value.charAt(0) + value.slice(1).toLowerCase();
}

