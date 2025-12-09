import React, { useEffect, useState, useRef } from "react";
import './App.css'; // or your main CSS
import '@fontsource/poppins'; // if using npm package

/*
 App.jsx - React port of NetworkLabUI.java
 - graph with selectable nodes
 - import data dialog
 - roommates coloring
 - referral path coloring
 - test runner modal
 - chat history drawer (toggle)
 Uses fetch() to call the Java HTTP endpoints listed above.
*/

function App() {
  const [students, setStudents] = useState([]);
  const [graph, setGraph] = useState(null);        // { nodes:[], edges:[] } format
  const [showChat, setShowChat] = useState(false);
  const [importOpen, setImportOpen] = useState(false);
  const [testOutput, setTestOutput] = useState(null);
  const [selectedNode, setSelectedNode] = useState(null);
  const [edgeColors, setEdgeColors] = useState({}); // key "from|to" -> color
  const [nodeColors, setNodeColors] = useState({}); // name -> color
  const [targetCompany, setTargetCompany] = useState("");
  const graphRef = useRef();

  useEffect(() => {
    loadStudents();
    loadGraph();
  }, []);

  async function loadStudents() {
    try {
      const res = await fetch("http://localhost:8080/api/students");
      const arr = await res.json();
      setStudents(arr || []);
    } catch (err) {
      console.error("Failed to load students:", err);
      setStudents([]);
    }
  }

  async function loadGraph() {
    try {
      const res = await fetch("http://localhost:8080/api/graph");
      const raw = await res.json();
      // Accept either adjacency-map style or nodes/edges style
      if (raw.nodes && raw.edges) {
        setGraph(raw);
      } else {
        // convert { "A": [{neighbor:"B",weight:1}, ...], ... } -> nodes/edges
        const nodes = Object.keys(raw || {});
        const edges = [];
        for (const from of nodes) {
          (raw[from] || []).forEach(e => {
            edges.push({ from, to: e.neighbor, weight: e.weight });
          });
        }
        setGraph({ nodes, edges });
      }
    } catch (err) {
      console.error("Failed to load graph:", err);
      setGraph({ nodes: [], edges: [] });
    }
  }

  // Import Data (like your import button)
  async function handleImport(dataText) {
    try {
      const res = await fetch("http://localhost:8080/api/importData", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ data: dataText })
       });
      if (!res.ok) throw new Error(await res.text());
      await loadStudents();
      await loadGraph();
      setImportOpen(false);
      // reset UI affordances
      setTargetCompany("");
      setSelectedNode(null);
      setEdgeColors({});
      setNodeColors({});
    } catch (err) {
      alert("Import failed: " + err.message);
    }
  }

  // Compute Roommates -> color edges for roommate pairs
  async function handleRoommates() {
    try {
      const res = await fetch("http://localhost:8080/api/matchRoommates");
      if (!res.ok) throw new Error(await res.text());
      const map = await res.json(); // { "A":"B", ... }
      const newEdgeColors = { ...edgeColors };
      const newNodeColors = { ...nodeColors };

      Object.keys(map).forEach(a => {
        const b = map[a];
        if (!b) return;
        // only recolor if a < b lexicographically (same logic you had)
        if (a < b) {
          newEdgeColors[edgeKey(a, b)] = "#e53935"; // red
        }
        // optionally highlight the nodes
        newNodeColors[a] = "#000"; // leave nodes black by default
        newNodeColors[b] = "#000";
      });

      setEdgeColors(newEdgeColors);
      setNodeColors(newNodeColors);
    } catch (err) {
      alert("Failed to compute roommates: " + err.message);
    }
  }

  // Referral path: call referral endpoint, color path edges and nodes
  async function handleReferral() {
    if (!selectedNode) {
      alert("Select a student node first.");
      return;
    }
    if (!targetCompany.trim()) {
      alert("Enter a target company name.");
      return;
    }
    try {
      const res = await fetch("http://localhost:8080/api/referralPath", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ start: selectedNode.trim(), target: targetCompany.trim() })
      });
      if (!res.ok) throw new Error(await res.text());
      const path = await res.json(); // array of names
      if (!path || path.length === 0) {
        alert("No path found.");
        return;
      }

      const newEdgeColors = { ...edgeColors };
      const newNodeColors = { ...nodeColors };

      // color path edges blue and nodes green (except start maybe)
      for (let i = 0; i < path.length - 1; i++) {
        const a = path[i], b = path[i + 1];
        newEdgeColors[edgeKey(a, b)] = "#1e88e5"; // blue
        newNodeColors[b] = "#2e7d32"; // green for targets along path
      }
      setEdgeColors(newEdgeColors);
      setNodeColors(newNodeColors);
    } catch (err) {
      alert("Referral error: " + err.message);
    }
  }

  // Run test and show output modal
  async function runTest() {
    try {
      const res = await fetch("http://localhost:8080/api/runTest");
      if (!res.ok) throw new Error(await res.text());
      const txt = await res.text();
      setTestOutput(txt);
    } catch (err) {
      alert("Test failed: " + err.message);
    }
  }

  function edgeKey(a, b) {
    // store edges undirected in canonical order to match graph drawing
    return a < b ? `${a}|${b}` : `${b}|${a}`;
  }

  // Called by GraphPanel when a node is clicked
  function onSelectNode(name) {
    setSelectedNode(name);
    // Keep a small highlight on selected node
    setNodeColors(prev => ({ ...prev, [name]: "#00bcd4" }));
  }

  return (
    <div style={styles.app}>
      <h1>Longhorn Network Lab</h1>

      <div style={{ display: "flex", gap: 12 }}>
        <div style={{ flex: 1 }}>
          <div style={styles.controls}>
            <button onClick={() => setImportOpen(true)} onMouseEnter={e => e.currentTarget.style.background = "#094487ff"}
  onMouseLeave={e => e.currentTarget.style.background = "#4e9ceaff"} style={styles.btn}>Import Data</button>
            <button onClick={() => setShowChat(s => !s)} onMouseEnter={e => e.currentTarget.style.background = "#094487ff"}
  onMouseLeave={e => e.currentTarget.style.background = "#4e9ceaff"} style={styles.btn}>{showChat ? "Close Chat Viewer" : "Open Chat Viewer"}</button>
            <button onClick={handleRoommates} onMouseEnter={e => e.currentTarget.style.background = "#094487ff"}
  onMouseLeave={e => e.currentTarget.style.background = "#4e9ceaff"} style={styles.btn}>Compute Roommates</button>

            <label style={{ marginLeft: 8 }}>Target Company:</label>
            <input value={targetCompany} onChange={e => setTargetCompany(e.target.value)} style={styles.input} placeholder="Company name" />
            <button onClick={handleReferral} onMouseEnter={e => e.currentTarget.style.background = "#094487ff"}
  onMouseLeave={e => e.currentTarget.style.background = "#4e9ceaff"} style={styles.btn}>Find Referral Path</button>

            <button onClick={runTest} onMouseEnter={e => e.currentTarget.style.background = "#094487ff"}
  onMouseLeave={e => e.currentTarget.style.background = "#4e9ceaff"} style={styles.btn}>Test Functionality</button>

            <span style={{ marginLeft: 12 }}>{students.length} students</span>
          </div>

          <div style={{ marginTop: 12, background: "linear-gradient(135deg, #e518e5ff 0%, #0051ddff 100%)"}}>
            <GraphPanel
              graph={graph}
              students={students}
              selected={selectedNode}
              nodeColors={nodeColors}
              edgeColors={edgeColors}
              onSelectNode={onSelectNode}
              ref={graphRef}
            />
          </div>
        </div>

        <div style={{ width: 380 }}>
          {showChat && <ChatHistoryPanel students={students} />}
        </div>
      </div>

      {importOpen && <ImportModal onClose={() => setImportOpen(false)} onSubmit={handleImport} />}

      {testOutput !== null && <TestModal output={testOutput} onClose={() => setTestOutput(null)} />}

    </div>
  );
}

/* ---------------------------
   GraphPanel - circular layout with selectable nodes
   --------------------------- */
function GraphPanel({ graph, students, selected, nodeColors = {}, edgeColors = {}, onSelectNode }, ref) {
  const width = 700, height = 500;
  const radius = Math.min(width, height) / 3;
  const cx = width / 2, cy = height / 2;

  if (!graph || !graph.nodes) return <div style={{ ...styles.panel, padding: 20 }}>No graph loaded.</div>;

  const nodes = graph.nodes;
  const edges = graph.edges || [];

  const pos = {};
  nodes.forEach((n, i) => {
    const angle = (2 * Math.PI * i) / nodes.length;
    pos[n] = { x: cx + Math.cos(angle) * radius, y: cy + Math.sin(angle) * radius };
  });

  function handleClickNode(name) {
    onSelectNode && onSelectNode(name);
  }

  const keyOf = (a, b) => (a < b ? `${a}|${b}` : `${b}|${a}`);

  return (
    <div style={styles.panel}>
      <h3>Network Graph</h3>
      <svg width={width} height={height} style={{ 
    background: "radial-gradient(circle at center, #fff3e0 0%, #ffccbc 100%)",
    borderRadius: 12
  }}>
        {/* edges */}
        {edges.map((e, i) => {
          const p1 = pos[e.from], p2 = pos[e.to];
          if (!p1 || !p2) return null;
          const mx = (p1.x + p2.x) / 2, my = (p1.y + p2.y) / 2;
          const color = edgeColors[keyOf(e.from, e.to)] || "#bbb";
          return (
            <g key={i}>
              <line x1={p1.x} y1={p1.y} x2={p2.x} y2={p2.y} stroke={color} strokeWidth={2} />
              <text x={mx} y={my} fontSize="11" textAnchor="middle" fill="#555">{e.weight}</text>
            </g>
          );
        })}

        {/* nodes */}
        {nodes.map((n, i) => {
          const p = pos[n];
          const fill = nodeColors[n] || "#ff9800"; // default vibrant orange
          const isSelected = selected === n;
          return (
            <g
              key={n}
              transform={`translate(${p.x}, ${p.y})`}
              style={{ cursor: "pointer", transition: "transform 0.2s, fill 0.2s" }}
              onClick={() => handleClickNode(n)}
              onMouseEnter={e => e.currentTarget.setAttribute("transform", `translate(${p.x}, ${p.y}) scale(1.2)`)}
              onMouseLeave={e => e.currentTarget.setAttribute("transform", `translate(${p.x}, ${p.y}) scale(1)`)}
            >
              <circle r={isSelected ? 18 : 14} fill={fill} stroke={isSelected ? "#1976d2" : "#333"} strokeWidth={isSelected ? 3 : 1} />
              <text x={0} y={4} textAnchor="middle" fill="#fff" fontSize="11">{n}</text>
              <title>{n}</title>
            </g>
          );
        })}
      </svg>
    </div>
  );
}

/* ---------------------------
   ChatHistoryPanel - fetches /api/chat-history & /api/friend-requests
   --------------------------- */
function ChatHistoryPanel({ students = [] }) {
  const [chatHistory, setChatHistory] = useState({});
  const [friendHistory, setFriendHistory] = useState({});
  const [loading, setLoading] = useState(false);
  const [filterStudent, setFilterStudent] = useState("");

  useEffect(() => { refresh(); }, []);

  async function refresh() {
    setLoading(true);
    try {
      const [cRes, fRes] = await Promise.all([
        fetch("http://localhost:8080/api/chatHistory"),
        fetch("http://localhost:8080/api/friendRequestHistory")
      ]);
      if (!cRes.ok) throw new Error(await cRes.text());
      if (!fRes.ok) throw new Error(await fRes.text());
      const ch = await cRes.json();
      const fh = await fRes.json();
      setChatHistory(ch || {});
      setFriendHistory(fh || {});
    } catch (err) {
      alert("Failed to load history: " + err.message);
    } finally { setLoading(false); }
  }

  const renderMap = (m) => {
    if (!m || Object.keys(m).length === 0) return <div>No entries.</div>;
    const filtered = filterStudent ? { [filterStudent]: m[filterStudent] || [] } : m;
    return Object.keys(filtered).map(sender => (
      <div key={sender} style={{ marginBottom: 8 }}>
        <strong>{sender}</strong>
        <ul>
          {(filtered[sender] || []).map((it, i) => (<li key={i} style={{ whiteSpace: "pre-wrap" }}>{it}</li>))}
        </ul>
      </div>
    ));
  };

  return (
    <div style={{ ...styles.panel, padding: 12 }}>
      <h3>Chat / Friend Requests</h3>

      <div style={{ display: "flex", gap: 8, marginBottom: 8, alignItems: "center" }}>
        <button onClick={refresh} onMouseEnter={e => e.currentTarget.style.background = "#1565c0"}
  onMouseLeave={e => e.currentTarget.style.background = "#1976d2"}
  style={styles.btn}>
          {loading ? "Refreshing..." : "Refresh"}
        </button>
        <select value={filterStudent} onChange={e => setFilterStudent(e.target.value)} style={styles.input}>
          <option value="">-- All Students --</option>
          {students.map(s => <option key={s} value={s}>{s}</option>)}
        </select>
      </div>

      <div style={{ display: "flex", gap: 12 }}>
        <div style={{ flex: 1, maxHeight: 420, overflowY: "auto", padding: 8, border: "1px solid #eee", borderRadius: 6 }}>
          <h4>Friend Requests</h4>
          {renderMap(friendHistory)}
        </div>
        <div style={{ flex: 1, maxHeight: 420, overflowY: "auto", padding: 8, border: "1px solid #eee", borderRadius: 6 }}>
          <h4>Chat Messages</h4>
          {renderMap(chatHistory)}
        </div>
      </div>
    </div>
  );
}


/* ---------------------------
   ImportModal - simple modal with a textarea
   --------------------------- */
function ImportModal({ onClose, onSubmit }) {
  const [value, setValue] = useState("");

  return (
    <div style={styles.modalBackdrop}>
      <div style={styles.modal}>
        <h3>Paste Student Data</h3>
        <textarea value={value} onChange={e => setValue(e.target.value)} rows={12} style={{ width: "100%" }} />
        <div style={{ marginTop: 8, textAlign: "right" }}>
          <button onClick={() => { onSubmit(value); }} onMouseEnter={e => e.currentTarget.style.background = "#094487ff"}
  onMouseLeave={e => e.currentTarget.style.background = "#4e9ceaff"}
  style={styles.btn}>Import</button>
          <button onClick={onClose} style={{ ...styles.btn, marginLeft: 8, background: "#777" }}>Cancel</button>
        </div>
      </div>
    </div>
  );
}

/* ---------------------------
   TestModal - show test output text
   --------------------------- */
function TestModal({ output, onClose }) {
  return (
    <div style={styles.modalBackdrop}>
      <div style={{ ...styles.modal, width: 600, height: 480 }}>
        <h3>Test Results</h3>
        <pre style={{ whiteSpace: "pre-wrap", height: "80%", overflowY: "auto", background: "#f8f8f8", padding: 10 }}>{output}</pre>
        <div style={{ textAlign: "right" }}>
          <button onClick={onClose} style={styles.btn}>Close</button>
        </div>
      </div>
    </div>
  );
}

/* ---------------------------
   Styles
   --------------------------- */
const styles = {
  app: {
    padding: 16,
    fontFamily: "'Poppins', 'Segoe UI', Roboto, Arial, sans-serif", // modern rounded font
    color: "#E5C",
    minHeight: "100vh",
    background: "linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%)",
  },
  controls: {
    display: "flex",
    gap: 8,
    alignItems: "center",
    flexWrap: "wrap",
  },
  h1: {
    color: "#F0F"
  },
  btn: {
    padding: "8px 12px",
    borderRadius: 6,
    border: "none",
    background: "#1976d2",
    color: "#fff",
    cursor: "pointer",
    transition: "background 0.2s, transform 0.2s",
  },
  btnHover: {
    background: "#1565c0",
    transform: "scale(1.05)",
  },
  input: {
    padding: 8,
    borderRadius: 6,
    border: "1px solid #ccc",
    minWidth: 160,
  },
  panel: {
    background: "#ffffffcc", // slightly translucent white
    border: "1px solid #e6e6e6",
    padding: 10,
    borderRadius: 6,
    boxShadow: "0 4px 12px rgba(0,0,0,0.1)",
  },
  modalBackdrop: {
    position: "fixed",
    inset: 0,
    background: "rgba(0,0,0,0.35)",
    display: "flex",
    alignItems: "center",
    justifyContent: "center",
  },
  modal: {
    background: "#fff",
    padding: 12,
    borderRadius: 8,
    width: 640,
    maxWidth: "95%",
    boxShadow: "0 6px 20px rgba(0,0,0,0.2)",
  },
};


export default App;
