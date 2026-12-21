# Accessibility and styling: examples

Examples for rules 8 and 9 of [SKILL.md](../SKILL.md).
*PT: exemplos das regras 8 e 9. O código fica em inglês; as linhas PT explicam cada "Bad" (errado) e "Good" (certo).*

## 8. Accessibility: semantic HTML first, then aria

```tsx
// Bad
<div onClick={onClose}><XIcon /></div>

// Good
<button type="button" onClick={onClose} aria-label="Close dialog">
  <XIcon aria-hidden="true" />
</button>

// Good: label linked to input
<label htmlFor="email">Email</label>
<input id="email" type="email" aria-invalid={hasError} aria-describedby="email-error" />
{hasError && <p id="email-error" role="alert">Invalid email</p>}
```

*PT: errado: uma `div` clicável só com um ícone. Ela não recebe foco pelo Tab, não funciona com Enter e o leitor de tela não diz nada. Certo: um `<button>` de verdade, com `aria-label` ("Fechar janela") porque o botão só tem ícone, e o ícone com `aria-hidden` para não ser lido. Certo também: o `label` ligado ao campo por `htmlFor`/`id`; quando há erro, `aria-invalid` marca o campo, `aria-describedby` liga a mensagem a ele e `role="alert"` faz o leitor de tela anunciar o erro. Num projeto em português, os textos ficam em português ("Fechar janela", "E-mail inválido").*

## 9. Styling with Tailwind

```tsx
// Bad
<span style={{ color: isActive ? "green" : "gray", fontWeight: 600 }}>{label}</span>

// Good
<span className={clsx("font-semibold", isActive ? "text-green-600" : "text-gray-500")}>{label}</span>
```

*PT: errado: estilo inline com `style={{}}`, fora do design system e sem as cores do Tailwind. Certo: classes do Tailwind, com o `clsx` escolhendo a cor conforme `isActive` (verde quando ativo, cinza quando não).*
