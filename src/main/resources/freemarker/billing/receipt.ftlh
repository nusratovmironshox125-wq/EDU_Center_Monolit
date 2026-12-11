<!DOCTYPE html>
<html lang="uz">
<head>
    <meta charset="UTF-8">
    <title>Kvitansiya ${id}</title>
    <style>
        body { font-family: Arial, sans-serif; max-width: 520px; margin: 24px auto; color: #111827; }
        h1 { font-size: 20px; text-align: center; }
        table { width: 100%; border-collapse: collapse; margin: 12px 0; }
        th, td { border: 1px solid #d1d5db; padding: 6px 8px; text-align: left; }
        .amount { font-weight: bold; font-size: 16px; }
        @media print { button { display: none; } }
    </style>
</head>
<body>
<h1>EDU_Center — To'lov kvitansiyasi</h1>
<p>Kvitansiya: ${id}</p>
<p>O'quvchi: ${student}</p>
<p>Sana: ${paidAt}</p>
<p>To'lov turi: ${method}</p>
<p class="amount">Summa: ${amount} so'm</p>
<table>
    <tr><th>Davr</th><th>Yopilgan summa</th></tr>
    <#list allocations as a>
        <tr><td>${a.period}</td><td>${a.amount}</td></tr>
    </#list>
</table>
<#if credit?has_content><p>Oldindan to'lov (keyingi oylarga): ${credit}</p></#if>
<#if note?has_content><p>Izoh: ${note}</p></#if>
<button onclick="window.print()">Chop etish / PDF</button>
</body>
</html>
