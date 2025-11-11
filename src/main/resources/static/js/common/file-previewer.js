// Lógica reutilizable para previsualizar archivos (imágenes/documentos) en un modal.
// Se espera que el HTML contenga un contenedor con data-attributes para las URLs
// y botones con IDs específicos para los controles.

function initPreviewer(rootElement) {
    'use strict';

    const container = rootElement.querySelector('#equipoInlinePreviewContainer, #licenciaInlinePreviewContainer, #aplicativoInlinePreviewContainer');
    if (!container) return;

    // Usar IDs únicos para los botones de control
    const idPrefix = container.id.includes('equipo')
        ? 'equipoInlinePreview'
        : (container.id.includes('aplicativo') ? 'aplicativoInlinePreview' : 'inlinePreview');

    const zoomOutBtn = rootElement.querySelector(`#${idPrefix}ZoomOut`);
    const zoomInBtn = rootElement.querySelector(`#${idPrefix}ZoomIn`);
    const fitBtn = rootElement.querySelector(`#${idPrefix}Fit`);
    const rotateBtn = rootElement.querySelector(`#${idPrefix}Rotate`);
    const openNewBtn = rootElement.querySelector(`#${idPrefix}OpenNew`);
    const downloadBtn = rootElement.querySelector(`#${idPrefix}Download, #licenciaPreviewDownload`);

    let scale = 1;
    let rotation = 0;

    function clearContainer() {
        container.innerHTML = '';
    }

    function setToolbarFor(type) {
        const isImage = type === 'image';
        [zoomOutBtn, zoomInBtn, fitBtn, rotateBtn].forEach(btn => {
            if (btn) btn.disabled = !isImage;
        });
    }

    function renderImage(url) {
        clearContainer();
        const wrap = document.createElement('div');
        wrap.className = 'd-flex justify-content-center align-items-center p-3';
        const img = document.createElement('img');
        img.src = url;
        img.alt = 'Previsualización';
        img.className = 'img-fluid rounded shadow-sm';
        img.style.transition = 'transform 0.15s ease-in-out';
        wrap.appendChild(img);
        container.appendChild(wrap);

        scale = 1;
        rotation = 0;
        function applyTransform() { img.style.transform = `scale(${scale}) rotate(${rotation}deg)`; }

        if (zoomInBtn) zoomInBtn.onclick = () => { scale = Math.min(scale + 0.1, 5); applyTransform(); };
        if (zoomOutBtn) zoomOutBtn.onclick = () => { scale = Math.max(scale - 0.1, 0.2); applyTransform(); };
        if (fitBtn) fitBtn.onclick = () => { scale = 1; rotation = 0; applyTransform(); };
        if (rotateBtn) rotateBtn.onclick = () => { rotation = (rotation + 90) % 360; applyTransform(); };
    }

    function renderDoc(url) {
        clearContainer();
        const isPdf = /\.pdf($|\?)/i.test(url);
        const src = isPdf ? url : `https://view.officeapps.live.com/op/view.aspx?src=${encodeURIComponent(new URL(url, window.location.origin).href)}`;

        const ratio = document.createElement('div');
        ratio.className = 'ratio ratio-16x9';
        const iframe = document.createElement('iframe');
        iframe.className = 'w-100 h-100 border-0';
        iframe.src = src;
        iframe.setAttribute('allowfullscreen', '');
        ratio.appendChild(iframe);
        container.appendChild(ratio);

        [zoomInBtn, zoomOutBtn, fitBtn, rotateBtn].forEach(btn => { if (btn) btn.onclick = null; });
    }

    function render(type, url) {
        setToolbarFor(type);
        if (openNewBtn) openNewBtn.href = url || '#';
        if (downloadBtn) downloadBtn.href = url || '#';

        if (type === 'image') renderImage(url);
        else renderDoc(url);
    }

    const imgUrl = container.getAttribute('data-img-url');
    const docUrl = container.getAttribute('data-doc-url');

    if (docUrl && docUrl.trim() !== '') {
        render('doc', docUrl);
    } else if (imgUrl && imgUrl.trim() !== '') {
        render('image', imgUrl);
    } else {
        clearContainer();
        container.innerHTML = '<div class="text-muted p-4 text-center">No hay archivo para previsualizar.</div>';
        setToolbarFor(null);
    }
}

window.initPreviewer = initPreviewer;