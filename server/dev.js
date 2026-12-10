// 로컬 시연용 서버: Vercel 없이 api/extract.js를 내 컴퓨터에서 실행한다.
// 실행: (server 폴더에서) node --env-file=.env dev.js
// 에뮬레이터 앱은 http://10.0.2.2:3000/ 으로 접속한다.

const http = require("http");
const fs = require("fs");
const path = require("path");
const handler = require("./api/extract.js");

// 웹 체험 페이지(public/)도 Vercel처럼 같이 보여 준다
const PUBLIC = path.join(__dirname, "public");
const TYPES = { ".html": "text/html; charset=utf-8", ".js": "text/javascript", ".svg": "image/svg+xml", ".png": "image/png", ".webmanifest": "application/manifest+json" };

const PORT = process.env.PORT || 3000;

http.createServer((req, res) => {
  if (req.method === "GET" && !req.url.startsWith("/api/")) {
    const file = path.join(PUBLIC, path.normalize(decodeURIComponent(req.url.split("?")[0])).replace(/^[\\/]+/, "") || "index.html");
    if (!file.startsWith(PUBLIC)) { res.statusCode = 403; return res.end(); }
    return fs.readFile(fs.existsSync(file) && fs.statSync(file).isFile() ? file : path.join(PUBLIC, "index.html"), (err, data) => {
      if (err) { res.statusCode = 404; return res.end(); }
      res.setHeader("content-type", TYPES[path.extname(file)] || "text/html; charset=utf-8");
      res.end(data);
    });
  }
  let raw = "";
  req.on("data", (chunk) => (raw += chunk));
  req.on("end", async () => {
    try {
      req.body = raw ? JSON.parse(raw) : {};
    } catch (e) {
      req.body = {};
    }
    // Vercel의 res.status().json() 흉내
    res.status = (code) => { res.statusCode = code; return res; };
    res.json = (obj) => {
      res.setHeader("content-type", "application/json; charset=utf-8");
      res.end(JSON.stringify(obj));
    };
    const started = Date.now();
    await handler(req, res);
    console.log(req.method, req.url, "->", res.statusCode, (Date.now() - started) + "ms");
  });
}).listen(PORT, () => {
  console.log("로컬 서버 실행 중: http://localhost:" + PORT + " (웹 체험 페이지), /api/extract (API)");
  if (!process.env.AI_API_KEY) console.log("⚠ AI_API_KEY가 없어요. server/.env를 확인하세요.");
});
