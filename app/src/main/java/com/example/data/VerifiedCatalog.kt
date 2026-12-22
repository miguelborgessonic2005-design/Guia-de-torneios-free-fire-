package com.example.data

object VerifiedCatalog {

    val curatedTournaments: List<VerifiedTournament> = listOf(
        VerifiedTournament(
            id = "copa_ff_arena_br",
            title = "Copa Arena Brasil Squad",
            organizer = "Arena FF Verificada",
            prizeLabel = "R$ 5.000",
            prizeValueCents = 500_000L,
            entryFeeLabel = "Grátis",
            scheduleDate = "23/12/2026",
            scheduleTime = "20:00",
            dateBucket = DateBucket.HOJE.name,
            region = RegionCode.BR.name,
            mode = GameMode.SQUAD.name,
            platform = PlatformType.GAMETV.name,
            registrationUrl = "https://www.game.tv/tournaments?game=free-fire",
            payoutHistory = "18 edições pagas via PIX com comprovante público",
            verified = true,
            featured = true
        ),
        VerifiedTournament(
            id = "liga_mobile_nordeste",
            title = "Liga Mobile Nordeste Open",
            organizer = "Circuito NE Esports",
            prizeLabel = "R$ 2.500",
            prizeValueCents = 250_000L,
            entryFeeLabel = "Grátis",
            scheduleDate = "24/12/2026",
            scheduleTime = "19:30",
            dateBucket = DateBucket.SEMANA.name,
            region = RegionCode.NORDESTE.name,
            mode = GameMode.SQUAD.name,
            platform = PlatformType.DISCORD.name,
            registrationUrl = "https://discord.com/invite/freefirebrasil",
            payoutHistory = "9 edições anteriores quitadas em até 48h",
            verified = true,
            featured = false
        ),
        VerifiedTournament(
            id = "duo_rush_sudeste",
            title = "Desafio Duo Rush Sudeste",
            organizer = "Guilda SP Elite",
            prizeLabel = "R$ 1.200",
            prizeValueCents = 120_000L,
            entryFeeLabel = "Grátis",
            scheduleDate = "26/12/2026",
            scheduleTime = "21:00",
            dateBucket = DateBucket.SEMANA.name,
            region = RegionCode.SUDESTE.name,
            mode = GameMode.DUO.name,
            platform = PlatformType.GAMETV.name,
            registrationUrl = "https://www.game.tv/",
            payoutHistory = "11 edições pagas e auditadas pela comunidade",
            verified = true,
            featured = false
        ),
        VerifiedTournament(
            id = "solo_rei_capa_br",
            title = "Solo Rei do Capa Nacional",
            organizer = "Comunidade Pro FF",
            prizeLabel = "R$ 600",
            prizeValueCents = 60_000L,
            entryFeeLabel = "Grátis",
            scheduleDate = "22/12/2026",
            scheduleTime = "22:00",
            dateBucket = DateBucket.HOJE.name,
            region = RegionCode.BR.name,
            mode = GameMode.SOLO.name,
            platform = PlatformType.FORMULARIO.name,
            registrationUrl = "https://ffesports.garena.com/",
            payoutHistory = "14 edições pagas com transmissão ao vivo",
            verified = true,
            featured = false
        ),
        VerifiedTournament(
            id = "copa_latam_sul",
            title = "Copa Sul & LATAM Derby",
            organizer = "Aliança Sul FF",
            prizeLabel = "R$ 3.800",
            prizeValueCents = 380_000L,
            entryFeeLabel = "R$ 10 / Squad",
            scheduleDate = "04/01/2027",
            scheduleTime = "18:00",
            dateBucket = DateBucket.MES.name,
            region = RegionCode.LATAM.name,
            mode = GameMode.SQUAD.name,
            platform = PlatformType.DISCORD.name,
            registrationUrl = "https://discord.com/",
            payoutHistory = "7 temporadas concluídas com premiação confirmada",
            verified = true,
            featured = false
        ),
        VerifiedTournament(
            id = "norte_derby_mensal",
            title = "Copa Norte Raiz 4v4",
            organizer = "Norte Esports Oficial",
            prizeLabel = "R$ 900",
            prizeValueCents = 90_000L,
            entryFeeLabel = "Grátis",
            scheduleDate = "29/12/2026",
            scheduleTime = "20:30",
            dateBucket = DateBucket.SEMANA.name,
            region = RegionCode.NORTE.name,
            mode = GameMode.DERBY.name,
            platform = PlatformType.WHATSAPP.name,
            registrationUrl = "https://www.game.tv/tournaments?game=free-fire",
            payoutHistory = "6 edições pagas via transferência bancária",
            verified = true,
            featured = false
        )
    )

    /**
     * Exemplos educativos / casos reais de alertas de golpes conhecidos para orientar jogadores.
     */
    val curatedBannedAlerts: List<BannedAlert> = listOf(
        BannedAlert(
            id = "case_mega_pix_25k",
            tournamentName = "Mega Copa Diamante 25K (REMOVIDO)",
            organizerName = "Canal Rei dos Campos Fake",
            suspiciousUrl = "Link removido por segurança",
            reason = "Prometia R$ 25.000 sem histórico anterior e cobrava R$ 90 por squad adiantado. O grupo foi apagado antes da primeira sala.",
            testimonial = "\"Meu squad fez o PIX na sexta e no sábado ninguém mais respondeu. Ainda bem que avisei o grupo.\"",
            aiRiskScore = 97L,
            aiSummary = "Sinais críticos detectados: prêmio irreal sem histórico + taxa antecipada abusiva + sumiço após pagamento.",
            status = "BANNED"
        ),
        BannedAlert(
            id = "case_login_garena_clone",
            tournamentName = "Torneio VIP Free Fire Oficial (BANIDO)",
            organizerName = "Página Clone / Phishing",
            suspiciousUrl = "Link removido por segurança",
            reason = "O formulário de inscrição pedia senha do Facebook e código SMS para supostamente validar a vaga.",
            testimonial = "\"Quase coloquei meu login achando que era da Garena. Nenhum torneio real pede senha!\"",
            aiRiskScore = 99L,
            aiSummary = "Tentativa comprovada de roubo de conta (pedido de senha e código SMS).",
            status = "BANNED"
        ),
        BannedAlert(
            id = "case_derby_fantasma_03",
            tournamentName = "Derby Relâmpago R$ 2.000 (BANIDO)",
            organizerName = "Organizador @FF_Premios_BR (Banido)",
            suspiciousUrl = "Link removido por segurança",
            reason = "Campeonato aconteceu, mas após a final o organizador bloqueou os campeões e não pagou o prêmio prometido.",
            testimonial = "\"Temos print da tabela final em 1º lugar e do bloqueio no WhatsApp. Nunca mais entro sem ver histórico!\"",
            aiRiskScore = 91L,
            aiSummary = "Padrão de calote pós-torneio confirmado por múltiplos relatos da comunidade.",
            status = "BANNED"
        )
    )

    val antiScamRules: List<SafetyRuleItem> = listOf(
        SafetyRuleItem(
            id = "no_absurd_fee",
            title = "Nunca pague valores absurdos antes de jogar",
            description = "Golpistas prometem prêmios gigantes cobrando taxas altas antecipadas e somem depois do PIX.",
            isWarning = true
        ),
        SafetyRuleItem(
            id = "no_password",
            title = "Nunca entregue sua senha da conta",
            description = "Nenhum campeonato legítimo precisa da senha do seu e-mail, Facebook, Google ou VK. Basta seu ID do Free Fire.",
            isWarning = true
        ),
        SafetyRuleItem(
            id = "check_payouts",
            title = "Sempre confira se o torneio tem resultados antigos",
            description = "Veja prints de pagamento, comentários de vencedores confirmando que receberam e histórico do organizador.",
            isWarning = false
        ),
        SafetyRuleItem(
            id = "new_org",
            title = "Cuidado com organizador totalmente novo",
            description = "Se nunca fez torneio antes e já promete prêmio alto demais, desconfie e aguarde confirmação.",
            isWarning = true
        )
    )

    val positiveSignalsSummary: List<String> = listOf(
        "Prints de resultados antigos com provas de pagamento",
        "Comentários de jogadores confirmando que receberam",
        "Histórico com vários torneios realizados antes",
        "Valor do prêmio realista para a modalidade",
        "Nunca pede senha da conta nem dados pessoais"
    )

    val scamSignalsSummary: List<String> = listOf(
        "Promete prêmio gigante sem nenhum histórico",
        "Pede senha da conta Free Fire ou login social",
        "Pede pagamento antecipado muito caro",
        "Organizador totalmente novo sem torneios anteriores",
        "Sumiu depois de torneio anterior sem pagar"
    )

    val verificationChecklist: List<SafetyRuleItem> = listOf(
        SafetyRuleItem(
            id = "chk_history",
            title = "Conferi resultados e pagamentos de edições antigas",
            description = "A organização já realizou e pagou torneios anteriores.",
            isWarning = false
        ),
        SafetyRuleItem(
            id = "chk_no_login",
            title = "A inscrição NÃO pediu minha senha nem login social",
            description = "Apenas ID do jogo, nick e contato do capitão.",
            isWarning = false
        ),
        SafetyRuleItem(
            id = "chk_fee_ok",
            title = "A inscrição é gratuita ou tem taxa justa",
            description = "Sem cobranças surpresa ou depósitos suspeitos.",
            isWarning = false
        ),
        SafetyRuleItem(
            id = "chk_https",
            title = "O link oficial começa com https:// e é confiável",
            description = "Discord oficial, Game.tv, Garena ou formulário verificado.",
            isWarning = false
        ),
        SafetyRuleItem(
            id = "chk_rules",
            title = "Li as regras de pontuação, horário e prazo do PIX",
            description = "Sei exatamente como funciona a sala personalizada.",
            isWarning = false
        )
    )
}
