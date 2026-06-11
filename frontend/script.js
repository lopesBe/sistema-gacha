const API = 'http://localhost:8080';

const mensagem = document.getElementById('mensagem');
const gradeCaixas = document.getElementById('grade-caixas');
const corpoInventario = document.getElementById('corpo-inventario');
const listaHistorico = document.getElementById('lista-historico');
const btnDiaria = document.getElementById('btn-diaria');
const contadorDiaria = document.getElementById('contador-diaria');
const overlay = document.getElementById('overlay');
const caixaAnimada = document.getElementById('caixa-animada');
const cardRecompensa = document.getElementById('card-recompensa');
const campoBusca = document.getElementById('busca');
const containerFiltros = document.getElementById('filtros');

const RARIDADES = [
    { id: 'TODOS', nome: 'Todos' },
    { id: 'COMUM', nome: 'Comum' },
    { id: 'INCOMUM', nome: 'Incomum' },
    { id: 'RARO', nome: 'Raro' },
    { id: 'EPICO', nome: 'Épico' },
    { id: 'LENDARIO', nome: 'Lendário' },
    { id: 'EXCLUSIVO', nome: 'Exclusivo' },
];

let inventarioCache = [];
let filtroAtual = 'TODOS';
let tempoRestanteMs = 0;

document.getElementById('btn-continuar').addEventListener('click', () => overlay.classList.add('oculto'));
btnDiaria.addEventListener('click', resgatarDiaria);
document.getElementById('btn-trocar').addEventListener('click', trocarMoedas);
campoBusca.addEventListener('input', renderizarInventario);

async function trocarMoedas() {
    const campo = document.getElementById('qtd-moedas');
    const moedas = parseInt(campo.value, 10);
    if (!moedas || moedas < 5 || moedas % 5 !== 0) {
        mostrarMensagem('Informe uma quantidade múltipla de 5 moedas (5 🪙 = 1 💎).', 'erro');
        return;
    }
    if (!confirm(`Trocar ${moedas} moedas por ${moedas / 5} gemas?`)) return;
    try {
        const resposta = await fetch(`${API}/cambio/trocar/${moedas}`, { method: 'POST' });
        const dados = await resposta.json();
        if (!resposta.ok) throw new Error(dados.erro || 'Falha na troca');
        atualizarJogador(dados.jogador);
        campo.value = '';
        mostrarMensagem(dados.mensagem, 'sucesso');
    } catch (erro) {
        mostrarMensagem(erro.message, 'erro');
    }
}

montarFiltros();
carregarTudo();
setInterval(atualizarContador, 1000);

async function carregarTudo() {
    await Promise.all([carregarJogador(), carregarCaixas(), carregarInventario(), carregarHistorico()]);
}

async function carregarJogador() {
    try {
        const resposta = await fetch(`${API}/jogador`);
        if (!resposta.ok) throw new Error('Falha ao carregar o jogador');
        atualizarJogador(await resposta.json());
    } catch (erro) {
        mostrarMensagem('Erro: ' + erro.message + '. O servidor está rodando?', 'erro');
    }
}

function atualizarJogador(jogador) {
    document.getElementById('saldo-gemas').textContent = jogador.gemas;
    document.getElementById('saldo-moedas').textContent = jogador.moedas;
    tempoRestanteMs = jogador.tempoRestanteMs;
    atualizarContador(true);
}

function atualizarContador(semDecremento) {
    if (!semDecremento && tempoRestanteMs > 0) {
        tempoRestanteMs = Math.max(0, tempoRestanteMs - 1000);
    }
    if (tempoRestanteMs > 0) {
        btnDiaria.disabled = true;
        contadorDiaria.classList.remove('oculto');
        contadorDiaria.textContent = '⏳ Próximo resgate em ' + formatarTempo(tempoRestanteMs);
    } else {
        btnDiaria.disabled = false;
        contadorDiaria.classList.add('oculto');
    }
}

function formatarTempo(ms) {
    const total = Math.ceil(ms / 1000);
    const h = String(Math.floor(total / 3600)).padStart(2, '0');
    const m = String(Math.floor((total % 3600) / 60)).padStart(2, '0');
    const s = String(total % 60).padStart(2, '0');
    return `${h}:${m}:${s}`;
}

async function resgatarDiaria() {
    try {
        const resposta = await fetch(`${API}/diaria/resgatar`, { method: 'POST' });
        const dados = await resposta.json();
        if (!resposta.ok) {
            if (dados.tempoRestanteMs) {
                tempoRestanteMs = dados.tempoRestanteMs;
                atualizarContador(true);
            }
            throw new Error(dados.erro || 'Falha no resgate');
        }
        atualizarJogador(dados.jogador);
        mostrarMensagem(dados.mensagem, 'sucesso');
    } catch (erro) {
        mostrarMensagem(erro.message, 'erro');
    }
}

async function carregarCaixas() {
    try {
        const resposta = await fetch(`${API}/caixas`);
        if (!resposta.ok) throw new Error('Falha ao carregar as caixas');
        montarCaixas(await resposta.json());
    } catch (erro) {
        mostrarMensagem('Erro ao carregar caixas: ' + erro.message, 'erro');
    }
}

function montarCaixas(caixas) {
    gradeCaixas.innerHTML = '';
    caixas.forEach((caixa) => {
        const card = document.createElement('div');
        card.className = 'card-caixa caixa-' + caixa.id.toLowerCase();
        const linhas = caixa.recompensas.map((r) =>
            `<li><span class="badge" style="border-color:${r.cor};color:${r.cor}">${r.raridadeDescricao}</span> ${r.descricao} — <strong>${r.chance}%</strong></li>`).join('');
        card.innerHTML = `
            <div class="caixa-icone">📦</div>
            <h3>${caixa.nome}</h3>
            <p class="preco">💎 ${caixa.custo} gemas</p>
            <details>
                <summary>Recompensas e probabilidades</summary>
                <ul class="lista-loot">${linhas}</ul>
            </details>
            <button class="btn btn-abrir">Abrir Caixa</button>`;
        card.querySelector('.btn-abrir').addEventListener('click', () => abrirCaixa(caixa.id, caixa.nome));
        gradeCaixas.appendChild(card);
    });
}

function esperar(ms) {
    return new Promise((resolve) => setTimeout(resolve, ms));
}

async function abrirCaixa(id, nome) {
    overlay.classList.remove('oculto');
    cardRecompensa.classList.add('oculto');
    caixaAnimada.classList.remove('oculto');
    caixaAnimada.classList.add('tremer');
    try {
        const [resposta] = await Promise.all([
            fetch(`${API}/caixas/abrir/${id}`, { method: 'POST' }),
            esperar(1400),
        ]);
        const dados = await resposta.json();
        if (!resposta.ok) throw new Error(dados.erro || 'Falha ao abrir a caixa');
        mostrarRecompensa(dados.recompensa, nome);
        atualizarJogador(dados.jogador);
        await Promise.all([carregarInventario(), carregarHistorico()]);
    } catch (erro) {
        overlay.classList.add('oculto');
        mostrarMensagem(erro.message, 'erro');
    } finally {
        caixaAnimada.classList.remove('tremer');
    }
}

function mostrarRecompensa(recompensa, nomeCaixa) {
    caixaAnimada.classList.add('oculto');
    const icone = recompensa.tipo === 'MOEDAS' ? '🪙' : '🎁';
    document.getElementById('rec-icone').textContent = icone;
    document.getElementById('rec-nome').textContent = recompensa.descricao;
    const raridadeEl = document.getElementById('rec-raridade');
    raridadeEl.textContent = recompensa.raridadeDescricao;
    raridadeEl.style.color = recompensa.cor;
    let extra = 'Obtido na ' + nomeCaixa;
    if (recompensa.tipo === 'ITEM') {
        extra += recompensa.novo ? ' • Item novo!' : ` • Duplicata acumulada (x${recompensa.quantidade})`;
    }
    document.getElementById('rec-extra').textContent = extra;
    cardRecompensa.className = 'card-recompensa raridade-' + recompensa.raridade.toLowerCase();
    cardRecompensa.style.borderColor = recompensa.cor;
}

async function carregarInventario() {
    try {
        const resposta = await fetch(`${API}/inventario`);
        if (!resposta.ok) throw new Error('Falha ao carregar o inventário');
        const dados = await resposta.json();
        inventarioCache = dados.itens || [];
        renderizarInventario();
    } catch (erro) {
        mostrarMensagem('Erro ao listar inventário: ' + erro.message, 'erro');
    }
}

function montarFiltros() {
    containerFiltros.innerHTML = '';
    RARIDADES.forEach((r) => {
        const botao = document.createElement('button');
        botao.className = 'filtro' + (r.id === filtroAtual ? ' ativo' : '');
        botao.textContent = r.nome;
        botao.addEventListener('click', () => {
            filtroAtual = r.id;
            montarFiltros();
            renderizarInventario();
        });
        containerFiltros.appendChild(botao);
    });
}

function renderizarInventario() {
    const busca = campoBusca.value.trim().toLowerCase();
    const itens = inventarioCache.filter((item) =>
        (filtroAtual === 'TODOS' || item.raridade === filtroAtual)
        && item.nome.toLowerCase().includes(busca));

    corpoInventario.innerHTML = '';
    if (itens.length === 0) {
        corpoInventario.innerHTML = '<tr><td colspan="6" class="vazio">Nenhum item encontrado</td></tr>';
        return;
    }
    itens.forEach((item) => {
        const linha = document.createElement('tr');
        const tipo = item.classe !== '-' ? `${item.tipo} (${item.classe})` : item.tipo;
        linha.innerHTML = `
            <td>${item.nome}</td>
            <td>${tipo}</td>
            <td><span class="badge" style="border-color:${item.cor};color:${item.cor}">${item.raridadeDescricao}</span></td>
            <td>x${item.quantidade}</td>
            <td>💎 ${item.valorVenda}</td>
            <td><button class="btn-vender">Vender</button></td>`;
        linha.querySelector('.btn-vender').addEventListener('click', () => vender(item));
        corpoInventario.appendChild(linha);
    });
}

async function vender(item) {
    const confirmar = confirm(`Tem certeza que deseja vender este item?\n\n1x "${item.nome}" por ${item.valorVenda} gemas`);
    if (!confirmar) return;
    try {
        const resposta = await fetch(`${API}/inventario/vender/${encodeURIComponent(item.nome)}`, { method: 'POST' });
        const dados = await resposta.json();
        if (!resposta.ok) throw new Error(dados.erro || 'Falha na venda');
        atualizarJogador(dados.jogador);
        mostrarMensagem(dados.mensagem, 'sucesso');
        await carregarInventario();
    } catch (erro) {
        mostrarMensagem(erro.message, 'erro');
    }
}

async function carregarHistorico() {
    try {
        const resposta = await fetch(`${API}/historico`);
        if (!resposta.ok) throw new Error('Falha ao carregar o histórico');
        montarHistorico(await resposta.json());
    } catch (erro) {
        mostrarMensagem('Erro ao carregar histórico: ' + erro.message, 'erro');
    }
}

function montarHistorico(registros) {
    listaHistorico.innerHTML = '';
    if (!registros || registros.length === 0) {
        listaHistorico.innerHTML = '<li class="vazio">Nenhuma recompensa ainda</li>';
        return;
    }
    registros.forEach((r) => {
        const item = document.createElement('li');
        item.innerHTML = `
            <span class="badge" style="border-color:${r.cor};color:${r.cor}">${r.raridadeDescricao}</span>
            <strong>${r.descricao}</strong> — ${r.caixa}
            <span class="data">${r.dataFormatada}</span>`;
        listaHistorico.appendChild(item);
    });
}

function mostrarMensagem(texto, tipo) {
    mensagem.textContent = texto;
    mensagem.className = 'mensagem ' + tipo;
    setTimeout(() => mensagem.classList.add('oculto'), 4000);
}
