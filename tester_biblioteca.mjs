/**
 * Testador Automático — Api-Biblioteca (Spring Boot + JPA/Hibernate + X-Token)
 * Cobre todos os Requisitos Funcionais (RF01 a RF13) + Autenticação por Token (401/403/Logout)
 *
 * Uso: node tester_biblioteca.mjs [porta]
 * Padrão: porta 8080
 */

import http from "node:http";

const BASE = `http://localhost:${process.argv[2] ?? 8080}`;
const results = [];

// ─── HTTP helper ──────────────────────────────────────────────────────────────

function req(method, url, body = null, extraHeaders = {}) {
  return new Promise((resolve) => {
    const fullUrl = BASE + url;
    const payload = body !== null ? JSON.stringify(body) : null;
    const options = {
      method,
      headers: {
        "Content-Type": "application/json",
        ...(payload ? { "Content-Length": Buffer.byteLength(payload) } : {}),
        ...extraHeaders,
      },
    };
    const request = http.request(fullUrl, options, (res) => {
      let data = "";
      res.on("data", (c) => (data += c));
      res.on("end", () => {
        let json = null;
        try {
          json = JSON.parse(data);
        } catch {}
        resolve({ status: res.statusCode, body: json, raw: data });
      });
    });
    request.on("error", (e) => resolve({ status: 0, body: null, raw: e.message }));
    if (payload) request.write(payload);
    request.end();
  });
}

// ─── Assertion helpers ────────────────────────────────────────────────────────

let currentGroup = "";
const createdIds = {};
const tokens = {};

function tokenHeader(token) {
  return token ? { "X-Token": String(token) } : {};
}

async function resolveId(postRes, listEndpoint, uniqueField, uniqueValue, headers = {}) {
  if (postRes.body) {
    const id =
      postRes.body.id ??
      postRes.body.usuario?.id ??
      postRes.body.livro?.id ??
      postRes.body.exemplar?.id ??
      postRes.body.emprestimo?.id ??
      postRes.body.reserva?.id;

    if (id != null) return id;
  }

  if (!listEndpoint) return null;

  try {
    const listRes = await req("GET", listEndpoint, null, headers);
    if (!Array.isArray(listRes.body)) return null;

    const found = listRes.body.find(
      (item) => String(item[uniqueField]) === String(uniqueValue)
    );
    return found?.id ?? null;
  } catch {
    return null;
  }
}

function group(name) {
  currentGroup = name;
  console.log(`\n▶ ${name}`);
}

async function test(description, fn) {
  let passed = false;
  let detail = "";
  let statusGot = null;
  try {
    const result = await fn();
    passed = result.passed;
    detail = result.detail ?? "";
    statusGot = result.status ?? null;
  } catch (e) {
    detail = e.message;
  }
  const icon = passed ? "✓" : "✗";
  console.log(`  ${icon} ${description}${detail ? " — " + detail : ""}`);
  results.push({ group: currentGroup, description, passed, detail, status: statusGot });
}

function expect(res, expectedStatus) {
  const ok = res.status === expectedStatus;
  return {
    passed: ok,
    status: res.status,
    detail: ok ? `HTTP ${res.status}` : `esperado ${expectedStatus}, recebeu ${res.status}`,
  };
}

function expectAny(res, allowedStatuses) {
  const ok = allowedStatuses.includes(res.status);
  return {
    passed: ok,
    status: res.status,
    detail: ok
      ? `HTTP ${res.status}`
      : `esperado [${allowedStatuses.join(", ")}], recebeu ${res.status}`,
  };
}

const SUFFIX = Date.now().toString().slice(-5);

// ─── TESTES ───────────────────────────────────────────────────────────────────

// ── CONECTIVIDADE ─────────────────────────────────────────────────────────────
group("Conectividade (Rotas Públicas)");

await test("Servidor Spring Boot respondendo em GET /api/livros (sem token)", async () => {
  const r = await req("GET", "/api/livros");
  if (r.status === 0) return { passed: false, detail: "Servidor inacessível — " + r.raw };
  return { passed: r.status === 200, status: r.status, detail: `HTTP ${r.status}` };
});

// ── RF01 & RF03: CADASTRO, LOGIN COM TOKEN E SEGURANÇA ────────────────────────
group("RF01 & RF03 — Cadastro, Login com X-Token e Permissões");

await test("POST /api/auth/register cria usuário ADMIN (201/200)", async () => {
  const email = `admin.${SUFFIX}@biblioteca.com`;
  const r = await req("POST", "/api/auth/register", {
    nome: "Administrador Geral",
    email,
    senha: "admin123",
    telefone: "(11) 99999-0000",
    endereco: "Rua Central, 100",
    perfil: "ADMIN",
  });
  if (r.status === 200 || r.status === 201) {
    createdIds.admin = await resolveId(r);
    createdIds.adminEmail = email;
  }
  const ok = (r.status === 200 || r.status === 201) && !!createdIds.admin;
  return {
    passed: ok,
    status: r.status,
    detail: ok ? `HTTP ${r.status}, id=${createdIds.admin}` : `HTTP ${r.status} (id ausente ou erro)`,
  };
});

await test("POST /api/auth/register cria usuário OPERADOR (201/200)", async () => {
  const email = `operador.${SUFFIX}@biblioteca.com`;
  const r = await req("POST", "/api/auth/register", {
    nome: "Carlos Operador",
    email,
    senha: "oper123",
    telefone: "(11) 99999-0001",
    endereco: "Av. Balcão, 50",
    perfil: "OPERADOR",
  });
  if (r.status === 200 || r.status === 201) {
    createdIds.operador = await resolveId(r);
    createdIds.operadorEmail = email;
  }
  const ok = (r.status === 200 || r.status === 201) && !!createdIds.operador;
  return {
    passed: ok,
    status: r.status,
    detail: ok ? `HTTP ${r.status}, id=${createdIds.operador}` : `HTTP ${r.status} (id ausente ou erro)`,
  };
});

await test("POST /api/auth/register cria CLIENTE 1 (201/200)", async () => {
  const email = `joao.${SUFFIX}@teste.com`;
  const r = await req("POST", "/api/auth/register", {
    nome: "João da Silva",
    email,
    senha: "123456",
    telefone: "(11) 98888-0001",
    endereco: "Rua das Flores, 12",
    perfil: "CLIENTE",
  });
  if (r.status === 200 || r.status === 201) {
    createdIds.cliente1 = await resolveId(r);
    createdIds.cliente1Email = email;
  }
  const ok = (r.status === 200 || r.status === 201) && !!createdIds.cliente1;
  return {
    passed: ok,
    status: r.status,
    detail: ok ? `HTTP ${r.status}, id=${createdIds.cliente1}` : `HTTP ${r.status} (id ausente ou erro)`,
  };
});

await test("POST /api/auth/register cria CLIENTE 2 para fila de reserva (201/200)", async () => {
  const email = `maria.${SUFFIX}@teste.com`;
  const r = await req("POST", "/api/auth/register", {
    nome: "Maria Souza",
    email,
    senha: "123456",
    telefone: "(11) 98888-0002",
    endereco: "Av. Brasil, 200",
    perfil: "CLIENTE",
  });
  if (r.status === 200 || r.status === 201) {
    createdIds.cliente2 = await resolveId(r);
    createdIds.cliente2Email = email;
  }
  const ok = (r.status === 200 || r.status === 201) && !!createdIds.cliente2;
  return {
    passed: ok,
    status: r.status,
    detail: ok ? `HTTP ${r.status}, id=${createdIds.cliente2}` : `HTTP ${r.status} (id ausente ou erro)`,
  };
});

await test("POST /api/auth/register — e-mail duplicado retorna 400 ou 409", async () => {
  const r = await req("POST", "/api/auth/register", {
    nome: "Duplicado",
    email: createdIds.cliente1Email ?? "duplicado@teste.com",
    senha: "123",
    perfil: "CLIENTE",
  });
  return expectAny(r, [400, 409]);
});

await test("POST /api/auth/login (ADMIN) retorna 200 e gera token", async () => {
  const r = await req("POST", "/api/auth/login", {
    email: createdIds.adminEmail,
    senha: "admin123",
  });
  tokens.admin = r.body?.token ?? null;
  const ok = r.status === 200 && typeof tokens.admin === "string" && tokens.admin.length > 0;
  return {
    passed: ok,
    status: r.status,
    detail: ok ? `HTTP 200, token=${tokens.admin.slice(0, 8)}...` : `HTTP ${r.status} (campo 'token' ausente)`,
  };
});

await test("POST /api/auth/login (OPERADOR) retorna 200 e gera token", async () => {
  const r = await req("POST", "/api/auth/login", {
    email: createdIds.operadorEmail,
    senha: "oper123",
  });
  tokens.operador = r.body?.token ?? null;
  const ok = r.status === 200 && typeof tokens.operador === "string" && tokens.operador.length > 0;
  return {
    passed: ok,
    status: r.status,
    detail: ok ? `HTTP 200, token=${tokens.operador.slice(0, 8)}...` : `HTTP ${r.status} (campo 'token' ausente)`,
  };
});

await test("POST /api/auth/login (CLIENTE 1) retorna 200 e gera token", async () => {
  const r = await req("POST", "/api/auth/login", {
    email: createdIds.cliente1Email,
    senha: "123456",
  });
  tokens.cliente1 = r.body?.token ?? null;
  const ok = r.status === 200 && typeof tokens.cliente1 === "string" && tokens.cliente1.length > 0;
  return {
    passed: ok,
    status: r.status,
    detail: ok ? `HTTP 200, token=${tokens.cliente1.slice(0, 8)}...` : `HTTP ${r.status} (campo 'token' ausente)`,
  };
});

await test("POST /api/auth/login (CLIENTE 2) retorna 200 e gera token", async () => {
  const r = await req("POST", "/api/auth/login", {
    email: createdIds.cliente2Email,
    senha: "123456",
  });
  tokens.cliente2 = r.body?.token ?? null;
  const ok = r.status === 200 && typeof tokens.cliente2 === "string" && tokens.cliente2.length > 0;
  return {
    passed: ok,
    status: r.status,
    detail: ok ? `HTTP 200, token=${tokens.cliente2.slice(0, 8)}...` : `HTTP ${r.status} (campo 'token' ausente)`,
  };
});

await test("POST /api/auth/login — senha incorreta retorna 401", async () => {
  const r = await req("POST", "/api/auth/login", {
    email: createdIds.cliente1Email,
    senha: "senha-errada",
  });
  return expect(r, 401);
});

await test("Segurança — GET /api/usuarios SEM X-Token retorna 401", async () => {
  const r = await req("GET", "/api/usuarios");
  return expect(r, 401);
});

await test("Segurança — GET /api/usuarios com X-Token inválido retorna 401", async () => {
  const r = await req("GET", "/api/usuarios", null, tokenHeader("token-invalido-xyz"));
  return expect(r, 401);
});

await test("Segurança — POST /api/livros SEM X-Token retorna 401", async () => {
  const r = await req("POST", "/api/livros", {
    titulo: "Livro Sem Token",
    autor: "Autor Teste",
    isbn: `ISBN-NOTOK-${SUFFIX}`,
    categoria: "Teste",
  });
  return expect(r, 401);
});

await test("Segurança — GET /api/relatorios/mais-alugados SEM X-Token retorna 401", async () => {
  const r = await req("GET", "/api/relatorios/mais-alugados");
  return expect(r, 401);
});

await test("RF03 — CLIENTE com token válido tentando cadastrar livro retorna 403", async () => {
  if (!tokens.cliente1) return { passed: false, detail: "Token de cliente1 indisponível" };
  const r = await req(
    "POST",
    "/api/livros",
    {
      titulo: "Livro Sem Permissão",
      autor: "Autor Teste",
      isbn: `ISBN-BLK-${SUFFIX}`,
      categoria: "Teste",
    },
    tokenHeader(tokens.cliente1)
  );
  return expect(r, 403);
});

// ── RF02: GERENCIAMENTO DE PERFIL E HISTÓRICO ─────────────────────────────────
group("RF02 — Gerenciamento de Perfil e Histórico");

await test("GET /api/usuarios/:id com X-Token retorna dados do usuário (200)", async () => {
  if (!createdIds.cliente1 || !tokens.cliente1) return { passed: false, detail: "Dependências indisponíveis" };
  const r = await req("GET", `/api/usuarios/${createdIds.cliente1}`, null, tokenHeader(tokens.cliente1));
  return expect(r, 200);
});

await test("PUT /api/usuarios/:id com X-Token atualiza nome, telefone e endereço (200)", async () => {
  if (!createdIds.cliente1 || !tokens.cliente1) return { passed: false, detail: "Dependências indisponíveis" };
  const r = await req(
    "PUT",
    `/api/usuarios/${createdIds.cliente1}`,
    {
      nome: "João da Silva Atualizado",
      telefone: "(11) 97777-0001",
      endereco: "Rua Nova, 999 - Boituva/SP",
    },
    tokenHeader(tokens.cliente1)
  );
  return expect(r, 200);
});

await test("GET /api/usuarios/:id/historico com X-Token retorna histórico (200)", async () => {
  if (!createdIds.cliente1 || !tokens.cliente1) return { passed: false, detail: "Dependências indisponíveis" };
  const r = await req("GET", `/api/usuarios/${createdIds.cliente1}/historico`, null, tokenHeader(tokens.cliente1));
  return expect(r, 200);
});

await test("GET /api/usuarios/999999 com X-Token — ID inexistente retorna 404", async () => {
  if (!tokens.admin) return { passed: false, detail: "Token de admin indisponível" };
  const r = await req("GET", "/api/usuarios/999999", null, tokenHeader(tokens.admin));
  return expect(r, 404);
});

// ── RF04 & RF05: CATÁLOGO DE LIVROS E CONTROLE DE EXEMPLARES ──────────────────
group("RF04 & RF05 — Cadastro de Livros e Controle de Exemplares");

await test("POST /api/livros (ADMIN + X-Token) cadastra Livro 1 completo (201/200)", async () => {
  if (!tokens.admin) return { passed: false, detail: "Token de admin indisponível" };
  const isbn = `978-013235088-${SUFFIX}`;
  const r = await req(
    "POST",
    "/api/livros",
    {
      titulo: "Clean Code",
      autor: "Robert C. Martin",
      editora: "Prentice Hall",
      anoPublicacao: 2008,
      isbn,
      sinopse: "Boas práticas de engenharia de software e código limpo.",
      capaUrl: "https://exemplo.com/capas/clean-code.jpg",
      categoria: "Tecnologia",
      valorLocacao: 15.0,
      quantidadeDigital: 3,
    },
    tokenHeader(tokens.admin)
  );
  if (r.status === 200 || r.status === 201) {
    createdIds.livro1 = await resolveId(r, "/api/livros", "isbn", isbn);
  }
  const ok = (r.status === 200 || r.status === 201) && !!createdIds.livro1;
  return {
    passed: ok,
    status: r.status,
    detail: ok ? `HTTP ${r.status}, id=${createdIds.livro1}` : `HTTP ${r.status} (id ausente)`,
  };
});

await test("POST /api/livros (ADMIN + X-Token) cadastra Livro 2 para retirada presencial (201/200)", async () => {
  if (!tokens.admin) return { passed: false, detail: "Token de admin indisponível" };
  const isbn = `978-857522563-${SUFFIX}`;
  const r = await req(
    "POST",
    "/api/livros",
    {
      titulo: "Entendendo Algoritmos",
      autor: "Aditya Bhargava",
      editora: "Novatec",
      anoPublicacao: 2017,
      isbn,
      sinopse: "Guia ilustrado para programadores.",
      capaUrl: "https://exemplo.com/capas/algoritmos.jpg",
      categoria: "Tecnologia",
      valorLocacao: 12.0,
      quantidadeDigital: 2,
    },
    tokenHeader(tokens.admin)
  );
  if (r.status === 200 || r.status === 201) {
    createdIds.livro2 = await resolveId(r, "/api/livros", "isbn", isbn);
  }
  const ok = (r.status === 200 || r.status === 201) && !!createdIds.livro2;
  return {
    passed: ok,
    status: r.status,
    detail: ok ? `HTTP ${r.status}, id=${createdIds.livro2}` : `HTTP ${r.status} (id ausente)`,
  };
});

await test("GET /api/livros retorna lista do catálogo (rota pública, 200)", async () => {
  const r = await req("GET", "/api/livros");
  return expect(r, 200);
});

await test("GET /api/livros/:id retorna livro cadastrado (rota pública, 200)", async () => {
  if (!createdIds.livro1) return { passed: false, detail: "ID indisponível" };
  const r = await req("GET", `/api/livros/${createdIds.livro1}`);
  return expect(r, 200);
});

await test("RF05 — POST /api/livros/:id/exemplares (ADMIN + X-Token) cria exemplar do Livro 1 (201/200)", async () => {
  if (!createdIds.livro1 || !tokens.admin) return { passed: false, detail: "Dependências indisponíveis" };
  const codigo = `TOMBO-L1-${SUFFIX}`;
  const r = await req(
    "POST",
    `/api/livros/${createdIds.livro1}/exemplares`,
    { codigoPatrimonio: codigo },
    tokenHeader(tokens.admin)
  );
  if (r.status === 200 || r.status === 201) {
    createdIds.exemplar1 = await resolveId(
      r,
      `/api/livros/${createdIds.livro1}/exemplares`,
      "codigoPatrimonio",
      codigo
    );
  }
  const ok = (r.status === 200 || r.status === 201) && !!createdIds.exemplar1;
  return {
    passed: ok,
    status: r.status,
    detail: ok ? `HTTP ${r.status}, codigo=${codigo}` : `HTTP ${r.status}`,
  };
});

await test("RF05 — POST /api/livros/:id/exemplares (ADMIN + X-Token) cria exemplar do Livro 2 (201/200)", async () => {
  if (!createdIds.livro2 || !tokens.admin) return { passed: false, detail: "Dependências indisponíveis" };
  const codigo = `TOMBO-L2-${SUFFIX}`;
  const r = await req(
    "POST",
    `/api/livros/${createdIds.livro2}/exemplares`,
    { codigoPatrimonio: codigo },
    tokenHeader(tokens.admin)
  );
  if (r.status === 200 || r.status === 201) {
    createdIds.exemplar2 = await resolveId(
      r,
      `/api/livros/${createdIds.livro2}/exemplares`,
      "codigoPatrimonio",
      codigo
    );
  }
  const ok = (r.status === 200 || r.status === 201) && !!createdIds.exemplar2;
  return {
    passed: ok,
    status: r.status,
    detail: ok ? `HTTP ${r.status}, codigo=${codigo}` : `HTTP ${r.status}`,
  };
});

await test("RF05 — GET /api/livros/:id/exemplares lista exemplares com status DISPONIVEL (200)", async () => {
  if (!createdIds.livro1) return { passed: false, detail: "ID indisponível" };
  const r = await req("GET", `/api/livros/${createdIds.livro1}/exemplares`);
  const ok = r.status === 200 && Array.isArray(r.body) && r.body.some((e) => e.status === "DISPONIVEL");
  return {
    passed: ok,
    status: r.status,
    detail: ok ? `HTTP 200, ${r.body.length} exemplar(es) encontrado(s)` : `HTTP ${r.status}`,
  };
});

// ── RF06: BUSCA E FILTROS ─────────────────────────────────────────────────────
group("RF06 — Busca e Filtros no Catálogo");

await test("GET /api/livros/buscar?titulo=Clean encontra livro pelo título (200)", async () => {
  const r = await req("GET", "/api/livros/buscar?titulo=Clean");
  const ok = r.status === 200 && Array.isArray(r.body) && r.body.length > 0;
  return {
    passed: ok,
    status: r.status,
    detail: ok ? `HTTP 200, ${r.body.length} resultado(s)` : `HTTP ${r.status}, lista vazia ou erro`,
  };
});

await test("GET /api/livros/buscar?categoria=Tecnologia filtra por categoria (200)", async () => {
  const r = await req("GET", "/api/livros/buscar?categoria=Tecnologia");
  const ok = r.status === 200 && Array.isArray(r.body) && r.body.length > 0;
  return {
    passed: ok,
    status: r.status,
    detail: ok ? `HTTP 200, ${r.body.length} resultado(s)` : `HTTP ${r.status}`,
  };
});

await test("GET /api/livros/buscar?titulo=LivroInexistenteXYZ retorna lista vazia (200)", async () => {
  const r = await req("GET", "/api/livros/buscar?titulo=LivroInexistenteXYZ");
  const ok = r.status === 200 && Array.isArray(r.body) && r.body.length === 0;
  return {
    passed: ok,
    status: r.status,
    detail: ok ? "HTTP 200, 0 resultados" : `HTTP ${r.status}`,
  };
});

// ── RF07: SOLICITAÇÃO DE LOCAÇÃO ──────────────────────────────────────────────
group("RF07 & RF11 — Solicitação de Locação e Cálculo de Taxa");

await test("POST /api/emprestimos (CLIENTE 1 + X-Token) — locação online do Livro 1 (201/200)", async () => {
  if (!createdIds.cliente1 || !createdIds.livro1 || !tokens.cliente1) {
    return { passed: false, detail: "Dependências indisponíveis" };
  }
  const r = await req(
    "POST",
    "/api/emprestimos",
    {
      usuarioId: createdIds.cliente1,
      livroId: createdIds.livro1,
      tipoRetirada: "RETIRADA_ONLINE",
    },
    tokenHeader(tokens.cliente1)
  );
  if (r.status === 200 || r.status === 201) {
    createdIds.emprestimo1 = r.body?.id ?? null;
  }
  const temValor = Number(r.body?.valorLocacao) > 0;
  const ok = (r.status === 200 || r.status === 201) && !!createdIds.emprestimo1 && temValor;
  return {
    passed: ok,
    status: r.status,
    detail: ok
      ? `HTTP ${r.status}, id=${createdIds.emprestimo1}, valorLocacao=${r.body.valorLocacao}`
      : `HTTP ${r.status}, valorLocacao=${r.body?.valorLocacao}`,
  };
});

await test("RF05 — Exemplar do Livro 1 mudou para status ALUGADO", async () => {
  if (!createdIds.livro1) return { passed: false, detail: "ID indisponível" };
  const r = await req("GET", `/api/livros/${createdIds.livro1}/exemplares`);
  const alugado = Array.isArray(r.body) && r.body.some((e) => e.status === "ALUGADO");
  return {
    passed: r.status === 200 && alugado,
    status: r.status,
    detail: alugado ? "Status atualizado para ALUGADO" : "Exemplar não mudou para ALUGADO",
  };
});

await test("POST /api/emprestimos — livro sem exemplar disponível retorna 400 ou 409", async () => {
  if (!createdIds.cliente2 || !createdIds.livro1 || !tokens.cliente2) {
    return { passed: false, detail: "Dependências indisponíveis" };
  }
  const r = await req(
    "POST",
    "/api/emprestimos",
    {
      usuarioId: createdIds.cliente2,
      livroId: createdIds.livro1,
      tipoRetirada: "ENVIO_DOMICILIO",
    },
    tokenHeader(tokens.cliente2)
  );
  return expectAny(r, [400, 409]);
});

await test("POST /api/emprestimos (OPERADOR + X-Token) — retirada PRESENCIAL no Livro 2 (201/200)", async () => {
  if (!createdIds.cliente1 || !createdIds.livro2 || !tokens.operador) {
    return { passed: false, detail: "Dependências indisponíveis" };
  }
  const r = await req(
    "POST",
    "/api/emprestimos",
    {
      usuarioId: createdIds.cliente1,
      livroId: createdIds.livro2,
      tipoRetirada: "PRESENCIAL",
    },
    tokenHeader(tokens.operador)
  );
  if (r.status === 200 || r.status === 201) {
    createdIds.emprestimo2 = r.body?.id ?? null;
  }
  const ok = (r.status === 200 || r.status === 201) && !!createdIds.emprestimo2;
  return {
    passed: ok,
    status: r.status,
    detail: ok ? `HTTP ${r.status}, id=${createdIds.emprestimo2}` : `HTTP ${r.status}`,
  };
});

// ── RF08 & RF09: RESERVAS E RENOVAÇÃO ─────────────────────────────────────────
group("RF08 & RF09 — Sistema de Reservas e Renovação");

await test("RF09 — PATCH /api/emprestimos/:id/renovar (X-Token) renova prazo sem reservas (200)", async () => {
  if (!createdIds.emprestimo1 || !tokens.cliente1) return { passed: false, detail: "Dependências indisponíveis" };
  const r = await req(
    "PATCH",
    `/api/emprestimos/${createdIds.emprestimo1}/renovar`,
    null,
    tokenHeader(tokens.cliente1)
  );
  const ok = r.status === 200 && (r.body?.quantidadeRenovacoes ?? 0) >= 1;
  return {
    passed: ok,
    status: r.status,
    detail: ok
      ? `HTTP 200, renovacoes=${r.body.quantidadeRenovacoes}, novaData=${r.body.dataPrevistaDevolucao}`
      : `HTTP ${r.status}`,
  };
});

await test("RF08 — POST /api/reservas (CLIENTE 2 + X-Token) entra na fila do Livro 1 (201/200)", async () => {
  if (!createdIds.cliente2 || !createdIds.livro1 || !tokens.cliente2) {
    return { passed: false, detail: "Dependências indisponíveis" };
  }
  const r = await req(
    "POST",
    "/api/reservas",
    {
      usuarioId: createdIds.cliente2,
      livroId: createdIds.livro1,
    },
    tokenHeader(tokens.cliente2)
  );
  if (r.status === 200 || r.status === 201) {
    createdIds.reserva1 = r.body?.id ?? null;
  }
  const ok = (r.status === 200 || r.status === 201) && !!createdIds.reserva1;
  return {
    passed: ok,
    status: r.status,
    detail: ok ? `HTTP ${r.status}, reservaId=${createdIds.reserva1}, status=${r.body.status}` : `HTTP ${r.status}`,
  };
});

await test("RF08 — GET /api/reservas/livro/:id (X-Token) lista fila de espera do Livro 1 (200)", async () => {
  if (!createdIds.livro1 || !tokens.cliente2) return { passed: false, detail: "Dependências indisponíveis" };
  const r = await req("GET", `/api/reservas/livro/${createdIds.livro1}`, null, tokenHeader(tokens.cliente2));
  const ok = r.status === 200 && Array.isArray(r.body) && r.body.length > 0;
  return {
    passed: ok,
    status: r.status,
    detail: ok ? `HTTP 200, ${r.body.length} na fila` : `HTTP ${r.status}`,
  };
});

await test("RF09 — PATCH /api/emprestimos/:id/renovar BLOQUEIA renovação pois há reserva pendente (400/409)", async () => {
  if (!createdIds.emprestimo1 || !tokens.cliente1) return { passed: false, detail: "Dependências indisponíveis" };
  const r = await req(
    "PATCH",
    `/api/emprestimos/${createdIds.emprestimo1}/renovar`,
    null,
    tokenHeader(tokens.cliente1)
  );
  return expectAny(r, [400, 409]);
});

// ── RF10 & RF11: DEVOLUÇÃO, FILA AUTOMÁTICA E MULTA ───────────────────────────
group("RF10 & RF11 — Registro de Devolução, Fila Automática e Multa");

await test("RF03 — CLIENTE tentando registrar devolução retorna 403", async () => {
  if (!createdIds.emprestimo1 || !tokens.cliente1) return { passed: false, detail: "Dependências indisponíveis" };
  const r = await req(
    "PATCH",
    `/api/emprestimos/${createdIds.emprestimo1}/devolver`,
    null,
    tokenHeader(tokens.cliente1)
  );
  return expect(r, 403);
});

await test("RF10 — PATCH /api/emprestimos/:id/devolver (OPERADOR + X-Token) devolve Livro 1 (200)", async () => {
  if (!createdIds.emprestimo1 || !tokens.operador) return { passed: false, detail: "Dependências indisponíveis" };
  const r = await req(
    "PATCH",
    `/api/emprestimos/${createdIds.emprestimo1}/devolver`,
    null,
    tokenHeader(tokens.operador)
  );
  const ok = r.status === 200 && r.body?.status === "DEVOLVIDO";
  return {
    passed: ok,
    status: r.status,
    detail: ok
      ? `HTTP 200, status=DEVOLVIDO, valorMulta=${r.body.valorMulta}`
      : `HTTP ${r.status}`,
  };
});

await test("RF10 — Exemplar do Livro 1 foi automaticamente marcado como RESERVADO", async () => {
  if (!createdIds.livro1) return { passed: false, detail: "ID indisponível" };
  const r = await req("GET", `/api/livros/${createdIds.livro1}/exemplares`);
  const reservado = Array.isArray(r.body) && r.body.some((e) => e.status === "RESERVADO");
  return {
    passed: r.status === 200 && reservado,
    status: r.status,
    detail: reservado ? "Exemplar atualizado para RESERVADO" : "Exemplar não mudou para RESERVADO",
  };
});

await test("RF10 — Reserva do CLIENTE 2 avançou para status DISPONIVEL", async () => {
  if (!createdIds.cliente2 || !tokens.cliente2) return { passed: false, detail: "Dependências indisponíveis" };
  const r = await req("GET", `/api/reservas/usuario/${createdIds.cliente2}`, null, tokenHeader(tokens.cliente2));
  const disp = Array.isArray(r.body) && r.body.some((res) => res.status === "DISPONIVEL");
  return {
    passed: r.status === 200 && disp,
    status: r.status,
    detail: disp ? "Reserva atualizada para DISPONIVEL" : "Reserva não avançou para DISPONIVEL",
  };
});

await test("RF10 — PATCH /api/emprestimos/:id/devolver (OPERADOR) devolve Livro 2 e libera exemplar (200)", async () => {
  if (!createdIds.emprestimo2 || !tokens.operador) return { passed: false, detail: "Dependências indisponíveis" };
  const r = await req(
    "PATCH",
    `/api/emprestimos/${createdIds.emprestimo2}/devolver`,
    null,
    tokenHeader(tokens.operador)
  );
  if (r.status !== 200) return expect(r, 200);
  const rEx = await req("GET", `/api/livros/${createdIds.livro2}/exemplares`);
  const disp = Array.isArray(rEx.body) && rEx.body.some((e) => e.status === "DISPONIVEL");
  return {
    passed: disp,
    status: r.status,
    detail: disp ? "Devolvido e exemplar voltou para DISPONIVEL" : "Exemplar não voltou para DISPONIVEL",
  };
});

await test("RF10 — Devolver empréstimo já devolvido retorna 400 ou 409", async () => {
  if (!createdIds.emprestimo1 || !tokens.operador) return { passed: false, detail: "Dependências indisponíveis" };
  const r = await req(
    "PATCH",
    `/api/emprestimos/${createdIds.emprestimo1}/devolver`,
    null,
    tokenHeader(tokens.operador)
  );
  return expectAny(r, [400, 409]);
});

// ── RF12: NOTIFICAÇÕES AUTOMÁTICAS ────────────────────────────────────────────
group("RF12 — Notificações Automáticas");

await test("GET /api/notificacoes/usuario/:cliente1 (X-Token) contém confirmação de locação (200)", async () => {
  if (!createdIds.cliente1 || !tokens.cliente1) return { passed: false, detail: "Dependências indisponíveis" };
  const r = await req("GET", `/api/notificacoes/usuario/${createdIds.cliente1}`, null, tokenHeader(tokens.cliente1));
  const found = Array.isArray(r.body) && r.body.some((n) => n.tipo === "CONFIRMACAO_LOCACAO");
  if (found) createdIds.notificacao1 = r.body[0].id;
  return {
    passed: r.status === 200 && found,
    status: r.status,
    detail: found ? `HTTP 200, ${r.body.length} notificação(ões)` : `HTTP ${r.status}, alerta não encontrado`,
  };
});

await test("GET /api/notificacoes/usuario/:cliente2 (X-Token) contém alerta de reserva disponível (200)", async () => {
  if (!createdIds.cliente2 || !tokens.cliente2) return { passed: false, detail: "Dependências indisponíveis" };
  const r = await req("GET", `/api/notificacoes/usuario/${createdIds.cliente2}`, null, tokenHeader(tokens.cliente2));
  const found = Array.isArray(r.body) && r.body.some((n) => n.tipo === "RESERVA_DISPONIVEL");
  return {
    passed: r.status === 200 && found,
    status: r.status,
    detail: found ? "HTTP 200, alerta RESERVA_DISPONIVEL presente" : `HTTP ${r.status}, alerta não encontrado`,
  };
});

await test("PATCH /api/notificacoes/:id/lida (X-Token) marca notificação como lida (200)", async () => {
  if (!createdIds.notificacao1 || !tokens.cliente1) return { passed: false, detail: "Dependências indisponíveis" };
  const r = await req(
    "PATCH",
    `/api/notificacoes/${createdIds.notificacao1}/lida`,
    null,
    tokenHeader(tokens.cliente1)
  );
  const ok = r.status === 200 && r.body?.lida === true;
  return {
    passed: ok,
    status: r.status,
    detail: ok ? "HTTP 200, lida=true" : `HTTP ${r.status}`,
  };
});

// ── RF13: RELATÓRIOS GERENCIAIS ───────────────────────────────────────────────
group("RF13 — Relatórios Gerenciais");

await test("GET /api/relatorios/mais-alugados (ADMIN + X-Token) retorna ranking (200)", async () => {
  if (!tokens.admin) return { passed: false, detail: "Token de admin indisponível" };
  const r = await req("GET", "/api/relatorios/mais-alugados", null, tokenHeader(tokens.admin));
  const ok = r.status === 200 && Array.isArray(r.body) && r.body.length > 0;
  return {
    passed: ok,
    status: r.status,
    detail: ok ? `HTTP 200, ${r.body.length} livro(s) no ranking` : `HTTP ${r.status}`,
  };
});

await test("GET /api/relatorios/usuarios-ativos (ADMIN + X-Token) retorna usuários ativos (200)", async () => {
  if (!tokens.admin) return { passed: false, detail: "Token de admin indisponível" };
  const r = await req("GET", "/api/relatorios/usuarios-ativos", null, tokenHeader(tokens.admin));
  const ok = r.status === 200 && Array.isArray(r.body) && r.body.length > 0;
  return {
    passed: ok,
    status: r.status,
    detail: ok ? `HTTP 200, ${r.body.length} usuário(s) ativo(s)` : `HTTP ${r.status}`,
  };
});

await test("GET /api/relatorios/inadimplentes (ADMIN + X-Token) retorna lista (200)", async () => {
  if (!tokens.admin) return { passed: false, detail: "Token de admin indisponível" };
  const r = await req("GET", "/api/relatorios/inadimplentes", null, tokenHeader(tokens.admin));
  return expect(r, 200);
});

await test("GET /api/relatorios/movimentacao (ADMIN + X-Token) retorna movimentação do período (200)", async () => {
  if (!tokens.admin) return { passed: false, detail: "Token de admin indisponível" };
  const hoje = new Date().toLocaleDateString("en-CA");
  const r = await req(
    "GET",
    `/api/relatorios/movimentacao?inicio=${hoje}&fim=${hoje}`,
    null,
    tokenHeader(tokens.admin)
  );
  const ok = r.status === 200 && Array.isArray(r.body) && r.body.length > 0;
  return {
    passed: ok,
    status: r.status,
    detail: ok ? `HTTP 200, ${r.body.length} movimentação(ões) hoje` : `HTTP ${r.status}`,
  };
});

await test("RF03 — CLIENTE com token válido tentando acessar relatório retorna 403", async () => {
  if (!tokens.cliente1) return { passed: false, detail: "Token de cliente1 indisponível" };
  const r = await req("GET", "/api/relatorios/mais-alugados", null, tokenHeader(tokens.cliente1));
  return expect(r, 403);
});

// ── LOGOUT E INVALIDAÇÃO DE SESSÃO ────────────────────────────────────────────
group("Logout e Invalidação do Token");

await test("POST /api/auth/logout invalida o token do CLIENTE 2 (200)", async () => {
  if (!tokens.cliente2) return { passed: false, detail: "Token de cliente2 indisponível" };
  const r = await req("POST", "/api/auth/logout", null, tokenHeader(tokens.cliente2));
  return expect(r, 200);
});

await test("GET /api/usuarios/:cliente2 com token revogado retorna 401", async () => {
  if (!createdIds.cliente2 || !tokens.cliente2) return { passed: false, detail: "Dependências indisponíveis" };
  const r = await req("GET", `/api/usuarios/${createdIds.cliente2}`, null, tokenHeader(tokens.cliente2));
  return expect(r, 401);
});

// ─── RELATÓRIO FINAL (terminal) ───────────────────────────────────────────────

const totalPass = results.filter((r) => r.passed).length;
const totalFail = results.filter((r) => !r.passed).length;
const totalTests = results.length;
const pct = totalTests > 0 ? Math.round((totalPass / totalTests) * 100) : 0;

console.log(`\n${"═".repeat(60)}`);
console.log("RESUMO POR GRUPO");
console.log("═".repeat(60));

const groupNames = [...new Set(results.map((r) => r.group))];
for (const g of groupNames) {
  const groupResults = results.filter((r) => r.group === g);
  const pass = groupResults.filter((r) => r.passed).length;
  const total = groupResults.length;
  const icon = pass === total ? "✓" : "✗";
  console.log(`  ${icon} ${g}: ${pass}/${total}`);
}

const failures = results.filter((r) => !r.passed);
if (failures.length > 0) {
  console.log(`\n${"═".repeat(60)}`);
  console.log("TESTES QUE FALHARAM");
  console.log("═".repeat(60));
  for (const f of failures) {
    console.log(`  ✗ [${f.group}] ${f.description}${f.detail ? " — " + f.detail : ""}`);
  }
}

console.log(`\n${"═".repeat(60)}`);
console.log(`RESULTADO FINAL: ${totalPass}/${totalTests} testes passaram (${pct}%)  |  ${totalFail} falha(s)`);
console.log("═".repeat(60));

process.exit(totalFail > 0 ? 1 : 0);
