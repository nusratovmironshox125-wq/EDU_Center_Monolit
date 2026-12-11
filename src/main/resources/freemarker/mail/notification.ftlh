<!DOCTYPE html>
<html lang="uz">
<head>
    <meta charset="UTF-8">
    <title>${title}</title>
</head>
<body style="font-family: Arial, sans-serif; color: #1f2937; background: #f3f4f6; padding: 24px;">
<div style="max-width: 560px; margin: 0 auto; background: #ffffff; border-radius: 8px; padding: 24px;">
    <h2 style="margin-top: 0; color: #1d4ed8;">EDU_Center</h2>
    <#if name?has_content>
        <p>Assalomu alaykum, ${name}!</p>
    </#if>
    <h3>${title}</h3>
    <#list body?split("\n") as line>
        <p style="margin: 4px 0;">${line}</p>
    </#list>
    <p style="margin-top: 24px;">
        <a href="${appUrl}" style="color: #1d4ed8;">Kabinetga kirish</a>
    </p>
    <p style="font-size: 12px; color: #6b7280;">Bu xabar avtomatik yuborildi, unga javob yozish shart emas.</p>
</div>
</body>
</html>
