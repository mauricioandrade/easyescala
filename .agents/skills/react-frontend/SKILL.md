---
name: react-frontend
description: React frontend rules and best practices for this project. Use this skill whenever you write, change, review or refactor React code (components, views, custom hooks, services, JSX/TSX, state, effects, Tailwind styling, accessibility, error and loading states), even if the user does not say "React" explicitly, e.g. "create the orders screen", "fix this form", "split this component".
---

# React Frontend

Follow these rules whenever you write or change frontend code. Also follow `.agents/rules/code-standards.md`, `.agents/rules/javascript-typescript.md`, `.agents/rules/folder-structure.md`, `.agents/rules/tests.md` and `.agents/rules/tests-frontend.md`.
All code, names and identifiers are in English. Lines starting with *PT:* are short Portuguese notes for the human reader; never write Portuguese comments in code.

Each rule links to its Bad/Good examples. Read the examples file only when you need it for the task at hand.
*PT: cada regra aponta para os exemplos num arquivo separado. Leia o arquivo de exemplos só quando a tarefa precisar.*

| Examples file | Rules |
|---|---|
| [references/components.md](references/components.md) | 1, 2, 3, 10, 14, 17 |
| [references/hooks-and-state.md](references/hooks-and-state.md) | 4, 5, 7, 11, 12, 13, 15 |
| [references/data-and-errors.md](references/data-and-errors.md) | 6, 16, 18 |
| [references/accessibility-and-styling.md](references/accessibility-and-styling.md) | 8, 9 |
| [references/setup.md](references/setup.md) | 12, 19 (ESLint, StrictMode, React Compiler) |

## Folder structure
Follow `folder-structure.md` (components, views, hooks, services, types, utils, assets).
*PT: a estrutura de pastas fica em `folder-structure.md`: componente só desenha, hook guarda a lógica, service fala com o backend, view (tela) junta tudo.*

## 1. Functional components only
Always write function components. Never create class components.
*PT: sempre componentes de função; componente de classe é coisa do React antigo.*
Examples: [components.md#1](references/components.md#1-functional-components-only)

## 2. Small, reusable components: max 30 lines
A component must not exceed 30 lines. If it grows, split it into smaller components.
*PT: no máximo 30 linhas por componente. Cresceu? Quebre em componentes menores que possam ser reaproveitados.*
Examples: [components.md#2](references/components.md#2-small-reusable-components-max-30-lines)

## 3. No props spreading
Pass props explicitly. Do not use `{...props}` to forward unknown props.
Exception: base components that only forward native HTML attributes (e.g. `Button` → `<button>`).
*PT: passe cada prop pelo nome, para ficar claro o que o componente recebe. A exceção é um componente base que só repassa atributos nativos do HTML.*
Examples: [components.md#3](references/components.md#3-no-props-spreading)

## 4. Avoid unnecessary useEffect
Do not use `useEffect` to derive data from props or state, or to react to user events. Compute during render or handle it in the event handler. Use effects only to sync with external systems.
*PT: `useEffect` não é para calcular valor a partir de props/estado nem para reagir a clique. Calcule direto na renderização ou no handler do evento. Efeito só para sincronizar com algo externo.*
Examples: [hooks-and-state.md#4](references/hooks-and-state.md#4-avoid-unnecessary-useeffect)

## 5. useMemo only for expensive calculations
Use `useMemo` to avoid recalculating expensive values on every re-render (large lists, heavy filtering/sorting) or to keep a stable reference. Do not wrap cheap expressions. If the project uses the React Compiler, do not add `useMemo` manually.
*PT: `useMemo` guarda o resultado de um cálculo caro entre as renderizações. Use só quando o cálculo pesa (ex.: filtrar e ordenar uma lista grande), não em contas simples.*
Examples: [hooks-and-state.md#5](references/hooks-and-state.md#5-usememo-only-for-expensive-calculations)

## 6. Backend access lives in services
Components never call `fetch`/`axios` directly. HTTP calls go in `src/services/`. Components get data through custom hooks.
*PT: componente nunca chama o backend direto. A chamada HTTP fica num service, e o componente recebe os dados por um hook.*
Examples: [data-and-errors.md#6](references/data-and-errors.md#6-backend-access-lives-in-services)

## 7. Logic in custom hooks (`use` prefix)
Move state, effects and data logic out of the component into a custom hook named `useSomething`. The component only renders.
*PT: a lógica (estado, efeitos, dados) vai para um hook próprio, sempre com o prefixo `use`. O componente fica só com o que aparece na tela.*
Examples: [hooks-and-state.md#7](references/hooks-and-state.md#7-logic-in-custom-hooks-use-prefix)

## 8. Accessibility: semantic HTML first, then aria-*
Use the right HTML element first (`button`, `a`, `label`, `nav`, `main`, `ul`). Add `aria-*` only when native HTML cannot express it (icon-only buttons, live regions, expanded/collapsed state). Every input needs a label. Everything must work with the keyboard.
*PT: use primeiro a tag HTML certa, que já vem acessível. `aria-*` só quando o HTML não resolve, como num botão só com ícone. Todo campo precisa de label e tudo tem que funcionar pelo teclado.*
Examples: [accessibility-and-styling.md#8](references/accessibility-and-styling.md#8-accessibility-semantic-html-first-then-aria)

## 9. Styling with Tailwind
Style only with Tailwind classes. No inline `style={{}}`, no CSS files per component. Use `clsx` for conditional classes.
*PT: estilo só com classes do Tailwind. Nada de `style={{}}` nem arquivo CSS por componente. Para classe condicional, use `clsx`.*
Examples: [accessibility-and-styling.md#9](references/accessibility-and-styling.md#9-styling-with-tailwind)

---

## Additional best practices

## 10. Stable, unique keys in lists
Every item in a list needs a `key` that is stable and unique among its siblings, usually the id from the data. Do not use the array index for lists that can be reordered, filtered or edited, and never generate keys during render (`Math.random()`, `crypto.randomUUID()`).
*PT: a `key` diz ao React qual item é qual entre as renderizações. Use o id do dado. Índice do array só em lista que nunca muda; chave aleatória faz o React recriar tudo a cada render.*
Examples: [components.md#10](references/components.md#10-stable-unique-keys-in-lists)

## 11. Keep components pure and update state immutably
Rendering must be a pure calculation: same props and state, same JSX. Do not change variables outside the component, props or state during render. Never mutate state objects or arrays; create new ones (spread, `map`, `filter`, `toSorted`).
*PT: renderizar é só calcular o JSX, sem efeito colateral. Nunca altere estado direto (`push`, `obj.x = ...`): crie um objeto ou array novo, senão o React não percebe a mudança.*
Examples: [hooks-and-state.md#11](references/hooks-and-state.md#11-keep-components-pure-and-update-state-immutably)

## 12. Follow the Rules of Hooks
Call hooks only at the top level of components and custom hooks: never inside conditions, loops, nested functions or after an early `return`. Keep `eslint-plugin-react-hooks` enabled and fix its warnings instead of disabling them; never silence `exhaustive-deps` with an `eslint-disable` comment.
*PT: hooks sempre no topo, na mesma ordem em toda renderização. O plugin de ESLint do React pega os erros; não desligue o aviso de dependências, corrija o código.*
Examples: [hooks-and-state.md#12](references/hooks-and-state.md#12-follow-the-rules-of-hooks), config in [setup.md](references/setup.md#eslint-plugin-react-hooks)

## 13. Minimal state, close to where it is used
Keep the smallest state possible: do not store what can be calculated from props or other state, and do not duplicate the same data in two states. Keep state in the component that uses it; lift it up only to the closest common parent when siblings need it.
*PT: guarde no estado só o mínimo. O que dá para calcular não vira estado, e o mesmo dado não fica em dois lugares. O estado mora perto de quem usa; só suba para o pai comum quando dois componentes precisarem.*
Examples: [hooks-and-state.md#13](references/hooks-and-state.md#13-minimal-state-close-to-where-it-is-used)

## 14. Never define a component inside another component
Declare every component at the top level of a module. A component defined inside another is recreated on every render, which resets its state and focus and hurts performance.
*PT: componente dentro de componente é recriado a cada renderização: perde o estado, perde o foco do input e fica lento. Declare sempre no nível do arquivo.*
Examples: [components.md#14](references/components.md#14-never-define-a-component-inside-another-component)

## 15. Clean up effects and avoid race conditions
When an effect subscribes, starts a timer or fetches data, return a cleanup function (unsubscribe, `clearInterval`, `AbortController.abort()`), so old requests do not overwrite new ones and nothing leaks after unmount. Prefer a data library (e.g. TanStack Query) if the project has one.
*PT: todo efeito que liga algo precisa desligar no retorno. No fetch, cancele a requisição antiga, senão a resposta atrasada sobrescreve a nova.*
Examples: [hooks-and-state.md#15](references/hooks-and-state.md#15-clean-up-effects-and-avoid-race-conditions)

## 16. Handle loading, error and empty states
Every screen that loads data shows a loading state, an error state and an empty state, not only the happy path. Wrap views in an error boundary (`react-error-boundary`) so one failing component does not blank the whole app.
*PT: toda tela com dados mostra carregando, erro e lista vazia. Um error boundary evita que um erro num componente derrube a tela inteira (tela branca).*
Examples: [data-and-errors.md#16](references/data-and-errors.md#16-handle-loading-error-and-empty-states)

## 17. Composition before prop drilling; Context with care
When a prop passes through components that do not use it, first try composition (pass `children` or components as props). Use Context for data that many distant components need and that changes rarely (theme, logged user, locale). Do not put fast-changing state in a single big Context.
*PT: prop atravessando vários níveis sem uso? Primeiro tente composição (`children`). Context é para dado global que muda pouco; estado que muda muito num Context grande faz tudo re-renderizar.*
Examples: [components.md#17](references/components.md#17-composition-before-prop-drilling-context-with-care)

## 18. Split code by route with lazy and Suspense
Load each view (route) with `lazy()` and show a fallback with `<Suspense>`, so the first page only downloads the code it needs.
*PT: cada tela é carregada só quando o usuário entra nela. O primeiro carregamento fica menor e mais rápido.*
Examples: [data-and-errors.md#18](references/data-and-errors.md#18-split-code-by-route-with-lazy-and-suspense)

## 19. Keep StrictMode on in development
Render the app inside `<StrictMode>`. It runs components and effects twice in development to expose impure renders and missing cleanups. Fix the cause; never remove StrictMode to hide a bug.
*PT: o StrictMode roda tudo duas vezes só em desenvolvimento, para revelar efeito sem limpeza e render impuro. Se algo quebrar, corrija; não desligue o StrictMode.*
Examples: [setup.md#19](references/setup.md#19-keep-strictmode-on-in-development)

## Before saying it is done
Run `npm run lint`, `npm run typecheck` and `npm test` in the frontend and fix every error.
*PT: antes de dizer que terminou, rode lint, typecheck e testes, e corrija tudo.*
