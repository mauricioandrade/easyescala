# Setup: examples

Project setup for rules 12 and 19 of [SKILL.md](../SKILL.md), plus the React Compiler note from rule 5.
*PT: configuração do projeto para as regras 12 e 19, mais a observação sobre o React Compiler da regra 5.*

## eslint-plugin-react-hooks

```js
// eslint.config.js (add to the config from javascript-typescript.md)
import reactHooks from "eslint-plugin-react-hooks";

export default [
  // ...other configs
  reactHooks.configs.flat.recommended,
];
```

```bash
npm install --save-dev eslint-plugin-react-hooks
```

The `recommended` preset reports Rules of Hooks violations as errors and missing effect dependencies (`exhaustive-deps`) as warnings. Fix them; do not disable them.
*PT: instale o plugin e acrescente `reactHooks.configs.flat.recommended` ao `eslint.config.js` que já existe (o de `javascript-typescript.md`). O preset `recommended` aponta como **erro** quem quebra as Regras dos Hooks (hook dentro de `if`, depois de `return`) e como **aviso** a dependência que falta num efeito (`exhaustive-deps`). Corrija o código; não desligue a regra.*

## 19. Keep StrictMode on in development

```tsx
// main.tsx
import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { App } from "./App";

createRoot(document.getElementById("root")!).render(
  <StrictMode>
    <App />
  </StrictMode>,
);
```

If an effect runs twice in development and something breaks (duplicated request, two subscriptions), the effect is missing a cleanup (rule 15). StrictMode has no effect in the production build.
*PT: o `main.tsx` renderiza o `App` dentro do `<StrictMode>`. Em desenvolvimento ele monta, desmonta e monta de novo cada componente. Se isso quebrar algo (requisição duplicada, duas assinaturas), falta a função de limpeza no efeito (regra 15). Em produção o StrictMode não faz nada.*

## React Compiler (rule 5)

If `babel-plugin-react-compiler` is in `package.json` or in `vite.config.ts`, the compiler memoizes components and values automatically. In that case do not add `useMemo`, `useCallback` or `memo` by hand.
*PT: se o projeto usa o React Compiler (`babel-plugin-react-compiler` no `package.json` ou no `vite.config.ts`), ele já memoriza componentes e valores sozinho. Então não escreva `useMemo`, `useCallback` nem `memo` à mão.*
