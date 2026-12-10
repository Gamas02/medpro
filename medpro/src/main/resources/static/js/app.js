// Funções comuns às páginas: token JWT, chamadas à API, menu, erros e paginação.

const token = () => localStorage.getItem('token');

function exigirLogin() {
    if (!token()) location.href = '/index.html';
}

function sair() {
    localStorage.removeItem('token');
    location.href = '/index.html';
}

// Chama a API com o token; devolve o JSON (ou null) ou lança Error com a mensagem do servidor.
async function api(metodo, url, corpo) {
    const resp = await fetch(url, {
        method: metodo,
        headers: { 'Content-Type': 'application/json', 'Authorization': 'Bearer ' + token() },
        body: corpo === undefined ? undefined : JSON.stringify(corpo)
    });
    if (resp.status === 401 || resp.status === 403) { sair(); throw new Error('Sessão expirada'); }
    const texto = await resp.text();
    const dados = texto ? JSON.parse(texto) : null;
    if (!resp.ok) {
        if (resp.status === 404) throw new Error('Registro não encontrado');
        if (Array.isArray(dados)) throw new Error(dados.map(e => `${e.campo}: ${e.mensagem}`).join('\n'));
        throw new Error(dados?.mensagem || `Erro ${resp.status}`);
    }
    return dados;
}

function mostrarErro(erro) {
    const div = document.getElementById('erro');
    div.textContent = erro ? erro.message : '';
    div.classList.toggle('d-none', !erro);
}

function mostrarSucesso(msg) {
    const div = document.getElementById('sucesso');
    div.textContent = msg || '';
    div.classList.toggle('d-none', !msg);
}

// Escapa texto vindo da API antes de pôr em innerHTML.
function esc(v) {
    return String(v ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[c]);
}

function menu(ativo) {
    const link = (href, nome) =>
        `<li class="nav-item"><a class="nav-link ${ativo === nome ? 'active' : ''}" href="${href}">${nome}</a></li>`;
    let usuario = '';
    try { usuario = JSON.parse(atob(token().split('.')[1])).sub; } catch { }
    document.body.insertAdjacentHTML('afterbegin', `
<nav class="navbar navbar-expand navbar-dark bg-dark px-3">
    <a class="navbar-brand" href="/consultas.html">MedPro</a>
    <ul class="navbar-nav me-auto">
        ${link('/consultas.html', 'Consultas')}
        ${link('/medicos.html', 'Médicos')}
        ${link('/pacientes.html', 'Pacientes')}
    </ul>
    <span class="navbar-text me-3">${esc(usuario)}</span>
    <button class="btn btn-outline-light btn-sm" onclick="sair()">Sair</button>
</nav>`);
}

function paginacao(pagina, irPara) {
    const div = document.getElementById('paginacao');
    div.innerHTML = `
<button class="btn btn-sm btn-outline-secondary" ${pagina.first ? 'disabled' : ''} id="anterior">Anterior</button>
<span class="mx-2">Página ${pagina.totalPages ? pagina.number + 1 : 0} de ${pagina.totalPages}</span>
<button class="btn btn-sm btn-outline-secondary" ${pagina.last ? 'disabled' : ''} id="proxima">Próxima</button>`;
    div.querySelector('#anterior').onclick = () => irPara(pagina.number - 1);
    div.querySelector('#proxima').onclick = () => irPara(pagina.number + 1);
}

// Campos de endereço, iguais para médico e paciente.
const CAMPOS_ENDERECO = ['logradouro', 'numero', 'complemento', 'bairro', 'cidade', 'uf', 'cep'];

function desenharEndereco(div) {
    const campo = (id, rotulo, col, extra = '') => `
<div class="col-md-${col} mb-3">
    <label for="${id}" class="form-label">${rotulo}</label>
    <input type="text" class="form-control" id="${id}" name="${id}" ${extra}>
</div>`;
    div.innerHTML = `<h5>Endereço</h5><div class="row">
        ${campo('logradouro', 'Logradouro', 6, 'required')}
        ${campo('numero', 'Número', 2)}
        ${campo('complemento', 'Complemento', 4)}
        ${campo('bairro', 'Bairro', 4, 'required')}
        ${campo('cidade', 'Cidade', 4, 'required')}
        ${campo('uf', 'UF', 1, 'required maxlength="2"')}
        ${campo('cep', 'CEP (só números)', 3, 'required pattern="\\d{8}"')}
    </div>`;
}

function lerEndereco(form) {
    return Object.fromEntries(CAMPOS_ENDERECO.map(c => [c, form.elements[c].value.trim() || null]));
}

function preencherEndereco(form, endereco) {
    CAMPOS_ENDERECO.forEach(c => form.elements[c].value = endereco?.[c] ?? '');
}

function formatarEndereco(e) {
    if (!e) return '';
    return `${e.logradouro}, ${e.numero ?? 's/n'} ${e.complemento ?? ''} - ${e.bairro}, ${e.cidade} - ${e.uf}, CEP: ${e.cep}`;
}

const somenteDigitos = v => v.replace(/\D/g, '');
