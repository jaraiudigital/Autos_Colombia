// Funciones para entrada de vehículos
function buscarVehiculoEntrada() {
    const placa = document.getElementById('placaEntrada').value;
    if (!placa) {
        mostrarMensaje('entrada', 'Por favor ingrese una placa', 'error');
        return;
    }

    fetch(`/parqueadero/api/entrada?placa=${placa}`)
        .then(response => response.json())
        .then(data => {
            if (data.error) {
                mostrarMensaje('entrada', data.error, 'error');
                document.getElementById('infoVehiculoEntrada').style.display = 'none';
            } else {
                document.getElementById('propietarioEntrada').textContent = data.vehiculo.usuarioId;
                document.getElementById('tipoEntrada').textContent = data.vehiculo.tipo;
                document.getElementById('marcaEntrada').textContent = data.vehiculo.marca;
                document.getElementById('modeloEntrada').textContent = data.vehiculo.modelo;

                const selectCelda = document.getElementById('celdaEntrada');
                selectCelda.innerHTML = '';
                data.celdasDisponibles.forEach(celda => {
                    const option = document.createElement('option');
                    option.value = celda.id;
                    option.textContent = `${celda.codigo} - ${celda.ubicacion} (${celda.tipo})`;
                    selectCelda.appendChild(option);
                });

                document.getElementById('infoVehiculoEntrada').style.display = 'block';
                mostrarMensaje('entrada', '', '');
            }
        })
        .catch(error => {
            console.error('Error:', error);
            mostrarMensaje('entrada', 'Error al buscar el vehículo', 'error');
        });
}

function registrarEntrada() {
    const placa = document.getElementById('placaEntrada').value;
    const celdaId = document.getElementById('celdaEntrada').value;

    fetch('/parqueadero/api/entrada', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({
            placa: placa,
            celdaId: parseInt(celdaId)
        })
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            mostrarMensaje('entrada', data.mensaje, 'success');
            document.getElementById('placaEntrada').value = '';
            document.getElementById('infoVehiculoEntrada').style.display = 'none';
        } else {
            mostrarMensaje('entrada', data.error, 'error');
        }
    })
    .catch(error => {
        console.error('Error:', error);
        mostrarMensaje('entrada', 'Error al registrar la entrada', 'error');
    });
}

// Funciones para salida de vehículos
function buscarVehiculoSalida() {
    const placa = document.getElementById('placaSalida').value;
    if (!placa) {
        mostrarMensaje('salida', 'Por favor ingrese una placa', 'error');
        return;
    }

    fetch(`/parqueadero/api/salida?placa=${placa}`)
        .then(response => response.json())
        .then(data => {
            if (data.error) {
                mostrarMensaje('salida', data.error, 'error');
                document.getElementById('infoVehiculoSalida').style.display = 'none';
            } else {
                document.getElementById('propietarioSalida').textContent = data.vehiculo.usuarioId;
                document.getElementById('tipoSalida').textContent = data.vehiculo.tipo;
                document.getElementById('horaEntrada').textContent = new Date(data.registro.fechaEntrada).toLocaleString();
                document.getElementById('horas').textContent = data.horas;
                document.getElementById('valorPagar').textContent = data.valor;
                document.getElementById('valorPagado').value = data.valor;

                document.getElementById('infoVehiculoSalida').style.display = 'block';
                mostrarMensaje('salida', '', '');
            }
        })
        .catch(error => {
            console.error('Error:', error);
            mostrarMensaje('salida', 'Error al buscar el vehículo', 'error');
        });
}

function registrarSalida() {
    const placa = document.getElementById('placaSalida').value;
    const valorPagado = document.getElementById('valorPagado').value;

    fetch('/parqueadero/api/salida', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({
            placa: placa,
            valorPagado: parseFloat(valorPagado)
        })
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            mostrarMensaje('salida', data.mensaje, 'success');
            document.getElementById('placaSalida').value = '';
            document.getElementById('infoVehiculoSalida').style.display = 'none';
        } else {
            mostrarMensaje('salida', data.error, 'error');
        }
    })
    .catch(error => {
        console.error('Error:', error);
        mostrarMensaje('salida', 'Error al registrar la salida', 'error');
    });
}

// Funciones para gestión de usuarios
function cargarUsuarios() {
    fetch('/parqueadero/api/usuarios')
        .then(response => response.json())
        .then(usuarios => {
            const tabla = document.getElementById('tablaUsuarios');
            tabla.innerHTML = '';
            usuarios.forEach(usuario => {
                const row = tabla.insertRow();
                row.insertCell(0).textContent = usuario.id;
                row.insertCell(1).textContent = usuario.nombre;
                row.insertCell(2).textContent = usuario.documento;
                row.insertCell(3).textContent = usuario.telefono;
                row.insertCell(4).textContent = usuario.email;
                const acciones = row.insertCell(5);
                acciones.innerHTML = `
                    <button class="btn btn-sm btn-warning" onclick="editarUsuario(${usuario.id})">Editar</button>
                    <button class="btn btn-sm btn-danger" onclick="eliminarUsuario(${usuario.id})">Eliminar</button>
                `;
            });
        })
        .catch(error => console.error('Error:', error));
}

function mostrarFormularioUsuario() {
    document.getElementById('formularioUsuario').style.display = 'block';
    document.getElementById('usuarioId').value = '';
    document.getElementById('nombre').value = '';
    document.getElementById('documento').value = '';
    document.getElementById('telefono').value = '';
    document.getElementById('email').value = '';
}

function cancelarUsuario() {
    document.getElementById('formularioUsuario').style.display = 'none';
}

function guardarUsuario() {
    const id = document.getElementById('usuarioId').value;
    const usuario = {
        nombre: document.getElementById('nombre').value,
        documento: document.getElementById('documento').value,
        telefono: document.getElementById('telefono').value,
        email: document.getElementById('email').value
    };

    if (id) {
        usuario.id = parseInt(id);
        fetch('/parqueadero/api/usuarios', {
            method: 'PUT',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(usuario)
        })
        .then(response => response.json())
        .then(() => {
            cargarUsuarios();
            cancelarUsuario();
        });
    } else {
        fetch('/parqueadero/api/usuarios', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(usuario)
        })
        .then(response => response.json())
        .then(() => {
            cargarUsuarios();
            cancelarUsuario();
        });
    }
}

function editarUsuario(id) {
    fetch('/parqueadero/api/usuarios')
        .then(response => response.json())
        .then(usuarios => {
            const usuario = usuarios.find(u => u.id === id);
            if (usuario) {
                document.getElementById('usuarioId').value = usuario.id;
                document.getElementById('nombre').value = usuario.nombre;
                document.getElementById('documento').value = usuario.documento;
                document.getElementById('telefono').value = usuario.telefono;
                document.getElementById('email').value = usuario.email;
                document.getElementById('formularioUsuario').style.display = 'block';
            }
        });
}

function eliminarUsuario(id) {
    if (confirm('¿Está seguro de eliminar este usuario?')) {
        fetch(`/parqueadero/api/usuarios?id=${id}`, {
            method: 'DELETE'
        })
        .then(() => cargarUsuarios());
    }
}

// Funciones para gestión de celdas
function cargarCeldas() {
    fetch('/parqueadero/api/celdas')
        .then(response => response.json())
        .then(celdas => {
            const tabla = document.getElementById('tablaCeldas');
            tabla.innerHTML = '';
            celdas.forEach(celda => {
                const row = tabla.insertRow();
                row.insertCell(0).textContent = celda.id;
                row.insertCell(1).textContent = celda.codigo;
                row.insertCell(2).textContent = celda.tipo;
                row.insertCell(3).innerHTML = `<span class="badge bg-${celda.estado === 'disponible' ? 'success' : 'danger'}">${celda.estado}</span>`;
                row.insertCell(4).textContent = celda.ubicacion;
                const acciones = row.insertCell(5);
                acciones.innerHTML = `
                    <button class="btn btn-sm btn-warning" onclick="editarCelda(${celda.id})">Editar</button>
                    <button class="btn btn-sm btn-danger" onclick="eliminarCelda(${celda.id})">Eliminar</button>
                `;
            });
        })
        .catch(error => console.error('Error:', error));
}

function mostrarFormularioCelda() {
    document.getElementById('formularioCelda').style.display = 'block';
    document.getElementById('celdaId').value = '';
    document.getElementById('codigo').value = '';
    document.getElementById('tipoCelda').value = 'carro';
    document.getElementById('ubicacion').value = '';
    document.getElementById('estadoCelda').value = 'disponible';
}

function cancelarCelda() {
    document.getElementById('formularioCelda').style.display = 'none';
}

function guardarCelda() {
    const id = document.getElementById('celdaId').value;
    const celda = {
        codigo: document.getElementById('codigo').value,
        tipo: document.getElementById('tipoCelda').value,
        ubicacion: document.getElementById('ubicacion').value,
        estado: document.getElementById('estadoCelda').value
    };

    if (id) {
        celda.id = parseInt(id);
        fetch('/parqueadero/api/celdas', {
            method: 'PUT',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(celda)
        })
        .then(response => response.json())
        .then(() => {
            cargarCeldas();
            cancelarCelda();
        });
    } else {
        fetch('/parqueadero/api/celdas', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(celda)
        })
        .then(response => response.json())
        .then(() => {
            cargarCeldas();
            cancelarCelda();
        });
    }
}

function editarCelda(id) {
    fetch('/parqueadero/api/celdas')
        .then(response => response.json())
        .then(celdas => {
            const celda = celdas.find(c => c.id === id);
            if (celda) {
                document.getElementById('celdaId').value = celda.id;
                document.getElementById('codigo').value = celda.codigo;
                document.getElementById('tipoCelda').value = celda.tipo;
                document.getElementById('ubicacion').value = celda.ubicacion;
                document.getElementById('estadoCelda').value = celda.estado;
                document.getElementById('formularioCelda').style.display = 'block';
            }
        });
}

function eliminarCelda(id) {
    if (confirm('¿Está seguro de eliminar esta celda?')) {
        fetch(`/parqueadero/api/celdas?id=${id}`, {
            method: 'DELETE'
        })
        .then(() => cargarCeldas());
    }
}

// Funciones auxiliares
function mostrarMensaje(tipo, mensaje, clase) {
    const elemento = document.getElementById(`mensaje${tipo.charAt(0).toUpperCase() + tipo.slice(1)}`);
    elemento.textContent = mensaje;
    elemento.className = clase;
    if (clase) {
        setTimeout(() => {
            elemento.textContent = '';
            elemento.className = '';
        }, 5000);
    }
}

// Cargar datos al iniciar
document.addEventListener('DOMContentLoaded', () => {
    cargarUsuarios();
    cargarCeldas();
});