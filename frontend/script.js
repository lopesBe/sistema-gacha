const API = 'http://localhost:8080';

const btnInvocar = document.getElementById('btn-invocar');
const btnListar = document.getElementById('btn-listar');
const cardResultado = document.getElementById('resultado');
const mensagem = document.getElementById('mensagem');
const corpoTabela = document.getElementById('corpo-tabela');

btnInvocar.addEventListener('click', invocarPersonagem);
btnListar.addEventListener('click', listarInventario);

async function invocarPersonagem() {
    btnInvocar.disabled = true;
    try {
        const resposta = await fetch(`${API}/gacha/invocar`, { method: 'POST' });
        const dados = await resposta.json();
        if (!resposta.ok) {
            throw new Error(dados.erro || 'Falha na invocação');
        }
        exibirResultado(dados.personagem);
        mostrarMensagem(dados.mensagem, 'sucesso');
        await listarInventario();
    } catch (erro) {
        mostrarMensagem('Erro ao invocar personagem: ' + erro.message, 'erro');
    } finally {
        btnInvocar.disabled = false;
    }
}

function exibirResultado(personagem) {
    cardResultado.classList.remove('oculto', 'comum', 'raro', 'lendario', 'revelar');
    void cardResultado.offsetWidth; // reinicia a animação de revelação

    document.getElementById('res-nome').textContent = personagem.nome;
    document.getElementById('res-classe').textContent = personagem.classe;
    document.getElementById('res-raridade').textContent = personagem.raridadeDescricao;
    document.getElementById('res-constelacao').textContent = 'C' + personagem.nivelConstelacao;

    cardResultado.classList.add(personagem.raridade.toLowerCase(), 'revelar');
}

async function listarInventario() {
    try {
        const resposta = await fetch(`${API}/inventario`);
        if (!resposta.ok) {
            throw new Error('Falha ao carregar o inventário');
        }
        const dados = await resposta.json();
        atualizarTabela(dados.personagens);
    } catch (erro) {
        mostrarMensagem('Erro ao listar inventário: ' + erro.message, 'erro');
    }
}

function atualizarTabela(personagens) {
    corpoTabela.innerHTML = '';
    if (!personagens || personagens.length === 0) {
        corpoTabela.innerHTML = '<tr><td colspan="4" class="vazio">Inventário vazio</td></tr>';
        return;
    }
    personagens.forEach((p) => {
        const linha = document.createElement('tr');
        linha.innerHTML = `
            <td>${p.nome}</td>
            <td>${p.classe}</td>
            <td><span class="badge ${p.raridade.toLowerCase()}">${p.raridadeDescricao}</span></td>
            <td>C${p.nivelConstelacao}</td>`;
        corpoTabela.appendChild(linha);
    });
}

function mostrarMensagem(texto, tipo) {
    mensagem.textContent = texto;
    mensagem.className = 'mensagem ' + tipo;
    setTimeout(() => mensagem.classList.add('oculto'), 4000);
}

// Carrega o inventário ao abrir a página
listarInventario();
