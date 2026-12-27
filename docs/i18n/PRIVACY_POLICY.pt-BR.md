# Política de Privacidade — InkMatrix

**Data de Vigência:** 27 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD, 89 Queens Head Road, Birmingham, Reino Unido  
**Contato:** maanindersinghsidhu@gmail.com  
**Política Online:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ink-matrix

## 1. Funcionamento Offline e Zero Rastreamento
O InkMatrix opera 100% offline por padrão para orçamentos de tamanhos, custos de tela/bordado e exportações de tickets ou CSV. Exibimos **zero anúncios** e não incluímos **nenhum SDK de publicidade de terceiros ou rastreadores de comportamento**.

## 2. Dados Armazenados Localmente
Orçamentos, custos de peças base, predefinições de estações Pantone e preferências de taxas por hora são armazenados localmente no seu dispositivo usando Android Room e DataStore Preferences.

## 3. Sincronização em Nuvem e Login com Google (Opcional)
Se você optar por entrar com o Google nas configurações, o InkMatrix utiliza o Google Credential Manager e um ambiente isolado do Firebase Authentication (`ink-matrix-bkdes`) junto com um banco de dados Cloud Firestore dedicado (`ink-matrix`) exclusivamente para fazer backup e sincronizar seus próprios orçamentos sob `/users/{uid}/`.

## 4. IA de Especificação de Arte (Gemini 2.5 Flash)
Quando você escolhe explicitamente uma imagem de mockup para estimativa por IA, a imagem selecionada é processada via Firebase AI Logic (`gemini-2.5-flash`) unicamente para retornar separações de cores e estimativas de pontos. Quando offline, o InkMatrix realiza análises heurísticas locais no dispositivo sem transmissão de rede.

## 5. Compras e Exclusão de Dados
Assinaturas in-app e desbloqueios vitalícios são processados pelo Google Play Billing. Para excluir dados locais, desinstale o aplicativo ou exclua os orçamentos salvos na aba Catálogo. Para solicitar a exclusão de dados na nuvem, entre em contato com `maanindersinghsidhu@gmail.com`.