// Frontend basico. Las restricciones de aqui son solo visuales: el backend vuelve a comprobarlo todo.
const ESTADOS = ['ABIERTA', 'EN_PROCESO', 'RESUELTA'];
const ROLES = ['ROLE_USER', 'ROLE_TECNICO', 'ROLE_ADMIN'];

function mostrar(texto, esError) {
    const m = document.getElementById('mensaje');
    m.textContent = texto;
    m.className = esError ? 'error' : 'ok';
}

// Lee el payload del JWT (solo para decidir que mostrar; no se verifica la firma en el cliente)
function datosToken() {
    const t = localStorage.getItem('token');
    if (!t) return null;
    try { return JSON.parse(atob(t.split('.')[1].replace(/-/g, '+').replace(/_/g, '/'))); }
    catch { return null; }
}
function tieneRol(...roles) {
    const d = datosToken();
    return !!d && d.roles.some(r => roles.includes(r));
}

// fetch que añade el token y convierte las respuestas de error en mensajes
async function api(metodo, url, cuerpo) {
    const headers = { 'Content-Type': 'application/json' };
    const token = localStorage.getItem('token');
    if (token) headers['Authorization'] = 'Bearer ' + token;
    const resp = await fetch(url, { method: metodo, headers, body: cuerpo ? JSON.stringify(cuerpo) : undefined });
    if (!resp.ok) {
        let detalle = '';
        try { const j = await resp.json(); detalle = j.message || j.error || ''; } catch {}
        if (resp.status === 401) detalle = 'No autenticado o token inválido/caducado. ' + detalle;
        if (resp.status === 403) detalle = 'Permiso denegado. ' + detalle;
        throw new Error(`Error ${resp.status}: ${detalle}`);
    }
    return resp.status === 204 ? null : resp.json();
}

function credenciales() {
    return { username: document.getElementById('username').value, password: document.getElementById('password').value };
}

async function registrar() {
    try { await api('POST', '/auth/register', credenciales()); mostrar('Usuario registrado. Ya puedes iniciar sesión.'); }
    catch (e) { mostrar(e.message, true); }
}

async function login() {
    try {
        const r = await api('POST', '/auth/login', credenciales());
        localStorage.setItem('token', r.token);
        mostrar('Sesión iniciada');
        pintarSesion();
    } catch (e) { mostrar(e.message, true); }
}

function logout() {
    localStorage.removeItem('token');
    mostrar('Sesión cerrada');
    pintarSesion();
}

function pintarSesion() {
    const d = datosToken();
    document.getElementById('zonaLogin').classList.toggle('oculto', !!d);
    document.getElementById('zonaApp').classList.toggle('oculto', !d);
    if (!d) return;
    document.getElementById('quien').textContent = d.username;
    document.getElementById('rol').textContent = d.roles.join(', ');
    document.getElementById('zonaAdmin').classList.toggle('oculto', !tieneRol('ROLE_ADMIN'));
    cargarIncidencias();
    if (tieneRol('ROLE_ADMIN')) cargarUsuarios();
}

async function crearIncidencia() {
    try {
        await api('POST', '/incidencias', {
            titulo: document.getElementById('titulo').value,
            descripcion: document.getElementById('descripcion').value
        });
        mostrar('Incidencia creada');
        cargarIncidencias();
    } catch (e) { mostrar(e.message, true); }
}

async function cargarIncidencias() {
    try {
        const lista = await api('GET', '/incidencias');
        const tbody = document.getElementById('tablaIncidencias');
        tbody.innerHTML = '';
        for (const i of lista) {
            const tr = document.createElement('tr');
            // textContent evita inyectar HTML que venga de otros usuarios
            [i.id, i.titulo, i.autor.username, i.fechaCreacion.replace('T', ' ').slice(0, 16)].forEach(v => {
                const td = document.createElement('td'); td.textContent = v; tr.appendChild(td);
            });
            const tdEstado = document.createElement('td');
            if (tieneRol('ROLE_TECNICO', 'ROLE_ADMIN')) {
                const sel = document.createElement('select');
                ESTADOS.forEach(e => sel.add(new Option(e, e, false, e === i.estado)));
                sel.onchange = () => cambiarEstado(i.id, sel.value);
                tdEstado.appendChild(sel);
            } else {
                const badge = document.createElement('span');
                badge.className = 'badge ' + i.estado;
                badge.textContent = i.estado.replace('_', ' ');
                tdEstado.appendChild(badge);
            }
            tr.appendChild(tdEstado);

            const tdAcc = document.createElement('td');
            const ver = document.createElement('button'); ver.textContent = 'Ver';
            ver.onclick = () => { document.getElementById('idBuscar').value = i.id; verIncidencia(); };
            tdAcc.appendChild(ver);
            if (tieneRol('ROLE_ADMIN')) {
                const del = document.createElement('button'); del.textContent = 'Eliminar'; del.className = 'peligro';
                del.onclick = () => eliminar(i.id);
                tdAcc.appendChild(del);
            }
            tr.appendChild(tdAcc);
            tbody.appendChild(tr);
        }
    } catch (e) { mostrar(e.message, true); }
}

async function verIncidencia() {
    const id = document.getElementById('idBuscar').value;
    const pre = document.getElementById('detalle');
    try { pre.textContent = JSON.stringify(await api('GET', '/incidencias/' + id), null, 2); mostrar('Incidencia ' + id); }
    catch (e) { pre.textContent = ''; mostrar(e.message, true); }
}

async function cambiarEstado(id, estado) {
    try { await api('PATCH', `/incidencias/${id}/estado`, { estado }); mostrar('Estado actualizado'); }
    catch (e) { mostrar(e.message, true); }
    cargarIncidencias();
}

async function eliminar(id) {
    if (!confirm('¿Eliminar la incidencia ' + id + '?')) return;
    try { await api('DELETE', '/incidencias/' + id); mostrar('Incidencia eliminada'); cargarIncidencias(); }
    catch (e) { mostrar(e.message, true); }
}

async function cargarUsuarios() {
    try {
        const lista = await api('GET', '/usuarios');
        const tbody = document.getElementById('tablaUsuarios');
        tbody.innerHTML = '';
        for (const u of lista) {
            const tr = document.createElement('tr');
            [u.id, u.username, u.rol].forEach(v => { const td = document.createElement('td'); td.textContent = v; tr.appendChild(td); });
            const td = document.createElement('td');
            const sel = document.createElement('select');
            ROLES.forEach(r => sel.add(new Option(r, r, false, r === u.rol)));
            const btn = document.createElement('button'); btn.textContent = 'Guardar';
            btn.onclick = () => cambiarRol(u.id, sel.value);
            td.append(sel, btn);
            tr.appendChild(td);
            tbody.appendChild(tr);
        }
    } catch (e) { mostrar(e.message, true); }
}

async function cambiarRol(id, rol) {
    try { await api('PUT', `/usuarios/${id}/rol`, { rol }); mostrar('Rol actualizado (el usuario debe volver a iniciar sesión)'); cargarUsuarios(); }
    catch (e) { mostrar(e.message, true); }
}

pintarSesion();