@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
package com.terapia.terasenior.ui.patient

internal actual fun dischargePrintingAvailable() = true
internal actual fun printDischargeText(text: String) = printInBrowser(text)
private fun printInBrowser(text: String): Unit = js("""{
    const w = window.open('', '_blank');
    if (!w) { window.alert('Permite las ventanas emergentes para imprimir el informe.'); return; }
    const d = w.document;
    d.title = 'Informe de alta';
    const style = d.createElement('style');
    style.textContent = '@page { margin: 20mm; } body { font: 12pt Arial, sans-serif; line-height: 1.4; } pre { white-space: pre-wrap; font: inherit; overflow-wrap: anywhere; }';
    d.head.appendChild(style);
    const content = d.createElement('pre');
    content.textContent = text;
    d.body.appendChild(content);
    w.focus(); w.print();
}""")
