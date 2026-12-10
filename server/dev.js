// 로컬 시연용 서버: Vercel 없이 api/extract.js를 내 컴퓨터에서 실행한다.
// 실행: (server 폴더에서) node --env-file=.env dev.js
// 에뮬레이터 앱은 http://10.0.2.2:3000/ 으로 접속한다.

const http = require("http");
const handler = require("./api/extract.js");

const PORT = process.env.PORT || 3000;

http.createServer((req, res) => {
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
  console.log("로컬 서버 실행 중: http://localhost:" + PORT + "/api/extract");
  if (!process.env.AI_API_KEY) console.log("⚠ AI_API_KEY가 없어요. server/.env를 확인하세요.");
});
