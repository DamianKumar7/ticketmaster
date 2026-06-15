"use client";

import { Play } from "lucide-react";
import { useState } from "react";
import { requestJson } from "@/lib/api";

const defaultQuery = `query {
  allEvents {
    id
    eventName
    eventDescription
    startDate
    venue { id name address }
    performer { id name }
  }
}`;

export function GraphqlConsole() {
  const [query, setQuery] = useState(defaultQuery);
  const [output, setOutput] = useState("");

  async function run() {
    try {
      const result = await requestJson<unknown>("/api/graphql", {
        method: "POST",
        body: JSON.stringify({ query })
      });
      setOutput(JSON.stringify(result, null, 2));
    } catch (error) {
      setOutput(error instanceof Error ? error.message : "GraphQL request failed.");
    }
  }

  return (
    <div className="grid two">
      <section className="panel">
        <div className="panel-header">
          <div>
            <h2>GraphQL Query</h2>
            <p>Runs against event-service through the Next.js proxy.</p>
          </div>
          <button onClick={run}>
            <Play size={16} /> Run
          </button>
        </div>
        <textarea value={query} onChange={event => setQuery(event.target.value)} style={{ minHeight: 360 }} />
      </section>

      <section className="panel">
        <div className="panel-header">
          <div>
            <h2>Result</h2>
            <p>Raw response from `/graphql`.</p>
          </div>
        </div>
        <pre>{output || "Run the query to inspect GraphQL data."}</pre>
      </section>
    </div>
  );
}
