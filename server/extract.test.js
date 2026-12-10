// 실행: (server 폴더에서) node --test
const test = require("node:test");
const assert = require("node:assert");
const { tooMany } = require("./api/extract.js");

test("같은 IP는 10분에 20번까지만 통과", () => {
  const t0 = 1_000_000;
  for (let i = 0; i < 20; i++) assert.equal(tooMany("1.1.1.1", t0 + i), false);
  assert.equal(tooMany("1.1.1.1", t0 + 20), true);   // 21번째는 막힘
  assert.equal(tooMany("2.2.2.2", t0 + 20), false);  // 다른 IP는 상관없음
  assert.equal(tooMany("1.1.1.1", t0 + 10 * 60 * 1000 + 1), false); // 10분 지나면 다시 됨
});
