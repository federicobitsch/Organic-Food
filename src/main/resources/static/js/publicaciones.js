const USAR_IMAGENES = true;
let todasLasChacras = [];
let imagenPreviewURL = null;

function normalizarTexto(texto) {
    return (texto || '')
        .toString()
        .toLowerCase()
        .normalize("NFD")
        .replace(/[\u0300-\u036f]/g, "");
}

async function cargarPublicaciones() {
    const container = document.getElementById('publicaciones-container');
    if (!container) return;

    try {
        const r = await fetch('/api/publicaciones');
        if (!r.ok) throw new Error("No se pudo obtener la lista");

        todasLasChacras = await r.json();
        renderizarChacras(todasLasChacras);
    } catch (e) {
        console.error("Error al cargar:", e);
        container.innerHTML = '<p style="color: red; padding: 20px;">No se pudieron cargar las chacras. Verifique la conexión al servidor.</p>';
    }
}

function renderizarChacras(listaChacras) {
    const container = document.getElementById('publicaciones-container');
    if (!container) return;

    container.innerHTML = '';

    container.style.display = 'grid';
    container.style.gridTemplateColumns = 'repeat(auto-fill, minmax(280px, 1fr))';
    container.style.justifyContent = 'center';
    container.style.gap = '25px';
    container.style.padding = '20px 0';


    if (!Array.isArray(listaChacras) || listaChacras.length === 0) {
        container.innerHTML = `
            <div style="grid-column: 1 / -1; text-align: center; padding: 30px; background: #ffffff; border-radius: 12px; border: 1px solid #c8e6c9;">
                <p style="color: #333; margin: 0 0 12px 0;">No se encontraron chacras con ese criterio.</p>
                <button type="button" onclick="limpiarBusqueda()" style="background: #2e7d32; color: white; border: none; padding: 8px 16px; border-radius: 6px; cursor: pointer; font-weight: bold;">
                    Ver todas
                </button>
            </div>
        `;
        return;
    }

    listaChacras.forEach(p => {
        const div = document.createElement('div');

        div.style.border = '2px solid #2e7d32';
        div.style.borderRadius = '12px';
        div.style.backgroundColor = '#ffffff';
        div.style.boxShadow = '0 6px 12px rgba(0,0,0,0.08)';
        div.style.overflow = 'hidden';
        div.style.cursor = 'pointer';
        div.style.transition = 'transform 0.2s, box-shadow 0.2s';

        div.onmouseover = () => {
            div.style.transform = 'translateY(-5px)';
            div.style.boxShadow = '0 12px 20px rgba(0,0,0,0.15)';
        };
        div.onmouseout = () => {
            div.style.transform = 'translateY(0)';
            div.style.boxShadow = '0 6px 12px rgba(0,0,0,0.08)';
        };

        div.onclick = (e) => {
            if (!e.target.closest('.admin-actions')) {
                window.location.href = `/chacra/${p.id}`;
            }
        };

        let htmlContent = '';

        if (USAR_IMAGENES && p.imagenPrincipal) {
            htmlContent += `<img src="${p.imagenPrincipal}" alt="${p.nombre}" style="width: 100%; height: 180px; object-fit: cover;">`;
        } else {
            htmlContent += `<div style="height: 10px; background-color: #2e7d32; width: 100%;"></div>`;
        }

        htmlContent += `
            <div style="padding: 20px;">
                <h3 style="margin: 0 0 10px 0; color: #1b5e20; font-size: 1.4rem;">${p.nombre}</h3>
                <p style="color: #666; font-size: 0.95rem; margin-bottom: 15px; min-height: 40px;">${p.descripcion || 'Sin descripción'}</p>
                <p style="margin: 5px 0; font-size: 0.9rem; color: #333;"><strong>Ubicación:</strong><br>${p.ubicacion || 'No especificada'}</p>
                <p style="margin: 5px 0; font-size: 0.9rem; color: #333;"><strong>Contacto:</strong> ${p.telefono || 'No disponible'}</p>
                <p style="margin: 15px 0 0 0; font-size: 0.9rem;">
                    <strong>Estado:</strong>
                    <span style="color: #2e7d32; font-weight: bold; text-transform: uppercase;">${p.estadoChacra}</span>
                </p>
            </div>
        `;

        if (window.location.pathname.includes('/admin')) {
            const safeNombre = (p.nombre || '').replace(/'/g, "\\'");
            const safeDesc = (p.descripcion || '').replace(/'/g, "\\'").replace(/\n/g, ' ');
            const safeUbic = (p.ubicacion || '').replace(/'/g, "\\'");

            htmlContent += `
                <div class="admin-actions" style="padding: 15px; background-color: #f1f8e9; border-top: 1px solid #c8e6c9; display: flex; justify-content: space-between;">
                    <button onclick="prepararEdicion(${p.id}, '${safeNombre}', '${safeDesc}', '${safeUbic}', '${p.estadoChacra}')" style="background-color: #0277bd; color: white; border: none; padding: 8px 12px; border-radius: 4px; cursor: pointer; font-weight: bold;">Editar</button>
                    <button onclick="eliminarPublicacion(${p.id})" style="background-color: #d32f2f; color: white; border: none; padding: 8px 12px; border-radius: 4px; cursor: pointer; font-weight: bold;">Eliminar</button>
                </div>
            `;
        }

        div.innerHTML = htmlContent;
        container.appendChild(div);
    });
}

function filtrarPublicaciones() {
    const input = document.getElementById('buscadorChacras');
    const btnLimpiar = document.getElementById('btnLimpiarBusqueda');
    if (!input) return;

    const termino = normalizarTexto(input.value.trim());

    if (btnLimpiar) {
        btnLimpiar.style.display = termino.length > 0 ? 'inline-block' : 'none';
    }

    if (!termino) {
        renderizarChacras(todasLasChacras);
        return;
    }

    const filtradas = todasLasChacras.filter(chacra => {
        const coincideNombre = normalizarTexto(chacra.nombre).includes(termino);
        const coincideDesc = normalizarTexto(chacra.descripcion).includes(termino);
        const coincideUbic = normalizarTexto(chacra.ubicacion).includes(termino);
        const coincideProducto = Array.isArray(chacra.productos) && chacra.productos.some(prod =>
                prod.activo !== false && (
                    normalizarTexto(prod.nombre).includes(termino) ||
                    normalizarTexto(prod.descripcion).includes(termino)
                )
        );
        return coincideNombre || coincideDesc || coincideUbic || coincideProducto;
    });

    renderizarChacras(filtradas);
}

function limpiarBusqueda() {
    const input = document.getElementById('buscadorChacras');
    if (input) {
        input.value = '';
        filtrarPublicaciones();
        input.focus();
    }
}

function convertirImagenBase64(archivo) {
    return new Promise((resolve, reject) => {
        const lector = new FileReader();
        lector.onload = () => resolve(lector.result);
        lector.onerror = () => reject(new Error("No se pudo leer la imagen"));
        lector.readAsDataURL(archivo);
    });
}

async function guardarPublicacion(event) {
    if (event) event.preventDefault();

    const elNombre = document.getElementById('nombreChacra');
    if (!elNombre) {
        console.error("No se encontró el elemento con id 'nombreChacra'");
        return;
    }

    const nombreInput = elNombre.value.trim();
    if (!nombreInput) {
        alert("El nombre de la chacra es obligatorio.");
        return;
    }

    try {
        const responseList = await fetch('/api/publicaciones');
        const publicaciones = await responseList.json();

        if (Array.isArray(publicaciones)) {
            const existe = publicaciones.some(p => p.nombre.toLowerCase() === nombreInput.toLowerCase());
            if (existe) {
                alert("¡Error! Ya tienes registrada una chacra con ese nombre.");
                return;
            }
        }

        const inputImagen = document.getElementById('imagenPrincipalFile');
        const archivoImagen = inputImagen?.files?.[0];
        let imagenPrincipal = '';

        if (archivoImagen) {
            const tiposPermitidos = ['image/jpeg', 'image/png', 'image/webp'];
            if (!tiposPermitidos.includes(archivoImagen.type)) {
                alert("Seleccioná una imagen JPG, PNG o WebP.");
                return;
            }
            if (archivoImagen.size > 5 * 1024 * 1024) {
                alert("La imagen no puede superar los 5 MB.");
                return;
            }
            imagenPrincipal = await convertirImagenBase64(archivoImagen);
        }

        const data = {
            nombre: nombreInput,
            descripcion: document.getElementById('descripcion')?.value || '',
            ubicacion: document.getElementById('ubicacionChacra')?.value || '',
            estadoChacra: document.getElementById('estadoChacra')?.value || 'DISPONIBLE',
            telefono: document.getElementById('telefono')?.value || '',
            imagenPrincipal: imagenPrincipal
        };

        const responseCreate = await fetch('/api/publicaciones/crear', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        });

        if (responseCreate.ok) {
            alert("¡Chacra publicada exitosamente en Organic Food!");
            cargarPublicaciones();

            if (document.getElementById('nombreChacra')) document.getElementById('nombreChacra').value = "";
            if (document.getElementById('descripcion')) document.getElementById('descripcion').value = "";
            if (document.getElementById('ubicacionChacra')) document.getElementById('ubicacionChacra').value = "";
            if (document.getElementById('telefono')) document.getElementById('telefono').value = "";
            if (document.getElementById('estadoChacra')) document.getElementById('estadoChacra').value = "DISPONIBLE";

            if (inputImagen) inputImagen.value = '';

            const preview = document.getElementById('chacra-preview');
            if (preview) {
                preview.removeAttribute('src');
                preview.style.display = 'none';
            }

            if (imagenPreviewURL) {
                URL.revokeObjectURL(imagenPreviewURL);
                imagenPreviewURL = null;
            }
        } else {
            alert("Error al guardar: " + await responseCreate.text());
        }
    } catch (error) {
        console.error("Error:", error);
        alert("Ocurrió un error de conexión con el servidor.");
    }
}

function previewChacraImage(event) {
    const archivo = event.target.files[0];
    const preview = document.getElementById('chacra-preview');

    if (imagenPreviewURL) {
        URL.revokeObjectURL(imagenPreviewURL);
        imagenPreviewURL = null;
    }

    if (!archivo) {
        if (preview) {
            preview.removeAttribute('src');
            preview.style.display = 'none';
        }
        return;
    }

    const tiposPermitidos = ['image/jpeg', 'image/png', 'image/webp'];
    if (!tiposPermitidos.includes(archivo.type)) {
        alert('Seleccioná una imagen JPG, PNG o WebP.');
        event.target.value = '';
        if (preview) preview.style.display = 'none';
        return;
    }

    if (archivo.size > 5 * 1024 * 1024) {
        alert('La imagen no puede superar los 5 MB.');
        event.target.value = '';
        if (preview) preview.style.display = 'none';
        return;
    }

    imagenPreviewURL = URL.createObjectURL(archivo);
    if (preview) {
        preview.src = imagenPreviewURL;
        preview.style.display = 'block';
    }
}

async function eliminarPublicacion(id) {
    if (!confirm('¿Estás seguro de que querés dar de baja esta chacra? Esta acción no se puede deshacer.')) return;
    try {
        const response = await fetch(`/api/publicaciones/eliminar/${id}`, { method: 'DELETE' });
        if (response.ok) {
            alert("Chacra eliminada del marketplace.");
            cargarPublicaciones();
        } else {
            alert("Error interno al intentar eliminar la chacra.");
        }
    } catch (error) {
        console.error("Error en la conexión:", error);
    }
}

document.addEventListener("DOMContentLoaded", cargarPublicaciones);
