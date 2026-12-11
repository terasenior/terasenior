package com.terapia.terasenior.ui.patient

internal actual fun dischargePrintingAvailable() = true
internal actual fun printDischargeText(text: String) {
    js("""{ const w = window.open('', '_blank'); if (!w) { window.alert('Permite las ventanas emergentes para imprimir el informe.'); } else { const d = w.document; d.title = 'Informe clínico'; const s = d.createElement('style'); s.textContent = '@page { margin: 20mm; } body { font: 12pt Arial, sans-serif; line-height: 1.4; } pre { white-space: pre-wrap; font: inherit; overflow-wrap: anywhere; }'; d.head.appendChild(s); const p = d.createElement('pre'); p.textContent = text; d.body.appendChild(p); w.focus(); w.print(); } }""")
}
