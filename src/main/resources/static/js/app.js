/* ==========================================================================
   Sistema de Chamados – comportamento no navegador (JavaScript puro)
   - validação básica de formulários (campos com data-validar)
   - confirmação antes de excluir (formulários com data-confirm)
   - contador de caracteres, máscara de telefone, menu móvel e avisos
   O servidor valida de novo (Bean Validation); aqui só evitamos o vai-e-volta.
   ========================================================================== */
(function () {
    'use strict';

    var REGEX_EMAIL = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

    // ---------- Validação ----------

    /** Retorna a mensagem de erro do campo ou '' quando está válido. */
    function mensagemDeErro(campo) {
        var valor = (campo.value || '').trim();

        if (campo.hasAttribute('required') && valor === '') {
            return campo.tagName === 'SELECT' ? 'Selecione uma opção.' : 'Preencha este campo.';
        }
        if (valor === '') {
            return '';
        }
        if (campo.type === 'email' && !REGEX_EMAIL.test(valor)) {
            return 'Informe um e-mail válido, como nome@empresa.com.';
        }
        var max = parseInt(campo.getAttribute('maxlength'), 10);
        if (max && valor.length > max) {
            return 'Use no máximo ' + max + ' caracteres.';
        }
        if (campo.getAttribute('data-mascara') === 'telefone') {
            var digitos = valor.replace(/\D/g, '');
            if (digitos.length < 10 || digitos.length > 11) {
                return 'Informe o telefone com DDD, por exemplo (47) 99999-9999.';
            }
        }
        return '';
    }

    function elementoDeErro(campo) {
        var caixa = campo.closest('.campo');
        if (!caixa) { return null; }
        var el = caixa.querySelector('.erro-js');
        if (!el) {
            el = document.createElement('small');
            el.className = 'erro-campo erro-js';
            el.setAttribute('role', 'alert');
            caixa.appendChild(el);
        }
        return el;
    }

    function limparErro(campo) {
        campo.classList.remove('invalido');
        campo.removeAttribute('aria-invalid');
        var caixa = campo.closest('.campo');
        if (!caixa) { return; }
        var js = caixa.querySelector('.erro-js');
        if (js) { js.remove(); }
        // Mensagem vinda do servidor deixa de valer assim que a pessoa edita o campo.
        var servidor = caixa.querySelector('.erro-servidor');
        if (servidor) { servidor.remove(); }
    }

    function validarCampo(campo) {
        var msg = mensagemDeErro(campo);
        if (msg) {
            campo.classList.add('invalido');
            campo.setAttribute('aria-invalid', 'true');
            var servidor = campo.closest('.campo') && campo.closest('.campo').querySelector('.erro-servidor');
            if (servidor) { servidor.remove(); }
            var el = elementoDeErro(campo);
            if (el) { el.textContent = msg; }
            return false;
        }
        limparErro(campo);
        return true;
    }

    function camposDoFormulario(form) {
        return Array.prototype.slice.call(
            form.querySelectorAll('input:not([type=hidden]):not([type=submit]), select, textarea')
        );
    }

    function configurarValidacao(form) {
        var campos = camposDoFormulario(form);

        campos.forEach(function (campo) {
            campo.addEventListener('blur', function () { validarCampo(campo); });
            var evento = campo.tagName === 'SELECT' ? 'change' : 'input';
            campo.addEventListener(evento, function () {
                if (campo.classList.contains('invalido')) { validarCampo(campo); }
            });
        });

        form.addEventListener('submit', function (e) {
            var primeiroInvalido = null;
            campos.forEach(function (campo) {
                if (!validarCampo(campo) && !primeiroInvalido) { primeiroInvalido = campo; }
            });
            if (primeiroInvalido) {
                e.preventDefault();
                e.stopImmediatePropagation();
                primeiroInvalido.focus();
            }
        });
    }

    // ---------- Confirmação de exclusão ----------

    function configurarConfirmacao(form) {
        form.addEventListener('submit', function (e) {
            if (!window.confirm(form.getAttribute('data-confirm'))) {
                e.preventDefault();
                e.stopImmediatePropagation();
            }
        });
    }

    // ---------- Evita envio duplo ----------

    function configurarEnvioUnico(form) {
        form.addEventListener('submit', function (e) {
            if (e.defaultPrevented) { return; }
            var botao = form.querySelector('button[type=submit]');
            if (botao) {
                // adia para o envio acontecer antes de desabilitar o botão
                window.setTimeout(function () { botao.disabled = true; }, 0);
            }
        });
    }

    // ---------- Contador de caracteres ----------

    function configurarContador(el) {
        var campo = document.getElementById(el.getAttribute('data-contador-de'));
        if (!campo) { return; }
        var max = parseInt(campo.getAttribute('maxlength'), 10);
        function atualizar() {
            el.textContent = campo.value.length + (max ? ' / ' + max : '') + ' caracteres';
        }
        campo.addEventListener('input', atualizar);
        atualizar();
    }

    // ---------- Máscara de telefone: (47) 99999-9999 ----------

    function mascararTelefone(texto) {
        var d = texto.replace(/\D/g, '').slice(0, 11);
        if (d.length === 0) { return ''; }
        if (d.length <= 2) { return '(' + d; }
        if (d.length <= 6) { return '(' + d.slice(0, 2) + ') ' + d.slice(2); }
        if (d.length <= 10) { return '(' + d.slice(0, 2) + ') ' + d.slice(2, 6) + '-' + d.slice(6); }
        return '(' + d.slice(0, 2) + ') ' + d.slice(2, 7) + '-' + d.slice(7);
    }

    function configurarMascara(campo) {
        if (campo.getAttribute('data-mascara') !== 'telefone') { return; }
        campo.value = mascararTelefone(campo.value);
        campo.addEventListener('input', function () {
            campo.value = mascararTelefone(campo.value);
        });
    }

    // ---------- Menu móvel ----------

    function configurarMenu() {
        var botao = document.getElementById('menu-toggle');
        var menu = document.getElementById('menu-principal');
        if (!botao || !menu) { return; }
        botao.addEventListener('click', function () {
            var aberto = menu.classList.toggle('aberto');
            botao.setAttribute('aria-expanded', aberto ? 'true' : 'false');
        });
    }

    // ---------- Avisos ----------

    function configurarAvisos() {
        document.querySelectorAll('.alerta').forEach(function (alerta) {
            var fechar = alerta.querySelector('.alerta__fechar');
            if (fechar) {
                fechar.addEventListener('click', function () { alerta.remove(); });
            }
            if (alerta.hasAttribute('data-auto-fechar')) {
                window.setTimeout(function () { alerta.remove(); }, 6000);
            }
        });
    }

    // ---------- Inicialização ----------

    document.addEventListener('DOMContentLoaded', function () {
        document.querySelectorAll('input[data-mascara]').forEach(configurarMascara);
        document.querySelectorAll('[data-contador-de]').forEach(configurarContador);

        // A ordem importa: confirmação -> validação -> envio único.
        document.querySelectorAll('form[data-confirm]').forEach(configurarConfirmacao);
        document.querySelectorAll('form[data-validar]').forEach(configurarValidacao);
        document.querySelectorAll('form').forEach(configurarEnvioUnico);

        configurarMenu();
        configurarAvisos();
    });

    // Ao voltar pelo histórico do navegador, reativa botões que ficaram desabilitados.
    window.addEventListener('pageshow', function (e) {
        if (e.persisted) {
            document.querySelectorAll('button[type=submit][disabled]').forEach(function (b) {
                b.disabled = false;
            });
        }
    });
})();
