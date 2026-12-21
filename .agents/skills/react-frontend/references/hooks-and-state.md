# Hooks and state: examples

Examples for rules 4, 5, 7, 11, 12, 13 and 15 of [SKILL.md](../SKILL.md).
*PT: exemplos das regras 4, 5, 7, 11, 12, 13 e 15. O código fica em inglês; as linhas PT explicam cada "Bad" (errado) e "Good" (certo).*

## 4. Avoid unnecessary useEffect

```tsx
// Bad
const [fullName, setFullName] = useState("");
useEffect(() => setFullName(`${firstName} ${lastName}`), [firstName, lastName]);

// Good
const fullName = `${firstName} ${lastName}`;
```

*PT: errado: guardar o nome completo num estado e atualizar com `useEffect`. Isso gera uma renderização extra e, por um instante, mostra o nome velho. Certo: calcular direto na renderização, porque é só juntar duas strings.*

## 5. useMemo only for expensive calculations

```tsx
// Bad: cheap calculation, useMemo only adds noise
const total = useMemo(() => price * quantity, [price, quantity]);

// Good
const total = price * quantity;

// Good: expensive calculation
const visibleProducts = useMemo(
  () => products.filter((p) => p.name.includes(search)).sort(byPrice),
  [products, search],
);
```

*PT: errado: `useMemo` numa multiplicação; custa mais guardar o resultado do que refazer a conta. Certo: a conta simples direto. Certo também: `useMemo` para filtrar e ordenar uma lista grande, que só é refeito quando `products` ou `search` mudam.*

## 7. Logic in custom hooks (`use` prefix)

```tsx
// hooks/useOrders.ts
export function useOrders() {
  const [orders, setOrders] = useState<Order[]>([]);
  const [error, setError] = useState<Error | null>(null);
  useEffect(() => {
    fetchOrders().then(setOrders).catch(setError);
  }, []);
  return { orders, error };
}
```

See rule 15 for the version with cleanup.
*PT: o hook `useOrders` guarda o estado dos pedidos e do erro e busca os dados pelo service. O componente só chama `const { orders, error } = useOrders()` e desenha a tela. A versão com cancelamento da requisição está na regra 15.*

## 11. Keep components pure and update state immutably

```tsx
// Bad: changes a variable outside the component during render
let renderCount = 0;
function Counter() {
  renderCount++;
  return <p>{renderCount}</p>;
}

// Bad: mutates state, React does not see the change
function addItem(item: CartItem) {
  cart.items.push(item);
  setCart(cart);
}

// Good: new object and new array
function addItem(item: CartItem) {
  setCart((current) => ({ ...current, items: [...current.items, item] }));
}

// Good: sort without mutating the original array
const sorted = products.toSorted(byPrice);
```

*PT: errado 1: alterar uma variável de fora durante a renderização; no StrictMode o número pula de 2 em 2, e o resultado depende de quantas vezes o React renderizou. Errado 2: `push` no array do estado e `setCart` com o mesmo objeto; o React compara a referência, acha que nada mudou e não atualiza a tela. Certo: criar um objeto novo com um array novo. Certo também: `toSorted`, que devolve uma cópia ordenada, enquanto `sort` altera o array original.*

## 12. Follow the Rules of Hooks

```tsx
// Bad: hook inside a condition and after an early return
function OrderDetails({ orderId }: OrderDetailsProps) {
  if (!orderId) return null;
  const { order } = useOrder(orderId);
  ...
}

// Good: hooks first, conditions after
function OrderDetails({ orderId }: OrderDetailsProps) {
  const { order, isLoading } = useOrder(orderId);
  if (!orderId || isLoading) return null;
  ...
}

// Bad: silencing the dependency warning
useEffect(() => {
  loadOrders(customerId);
  // eslint-disable-next-line react-hooks/exhaustive-deps
}, []);

// Good: declare the real dependency
useEffect(() => {
  loadOrders(customerId);
}, [customerId]);
```

*PT: errado 1: chamar o hook depois de um `return` antecipado. Em algumas renderizações ele roda e em outras não, a ordem dos hooks muda e o React quebra. Certo: todos os hooks no topo, as condições depois. Errado 2: desligar o aviso do ESLint; quando o cliente muda, os pedidos não recarregam. Certo: colocar `customerId` nas dependências.*

## 13. Minimal state, close to where it is used

```tsx
// Bad: redundant state, it can get out of sync with `items`
const [items, setItems] = useState<CartItem[]>([]);
const [total, setTotal] = useState(0);

// Good: derive it
const [items, setItems] = useState<CartItem[]>([]);
const total = items.reduce((sum, item) => sum + item.price * item.quantity, 0);

// Bad: the same object stored twice
const [selectedProduct, setSelectedProduct] = useState<Product | null>(null);

// Good: store the id, find the object
const [selectedId, setSelectedId] = useState<string | null>(null);
const selectedProduct = products.find((p) => p.id === selectedId);
```

*PT: errado 1: guardar o total num estado separado; basta esquecer um `setTotal` para o total ficar diferente dos itens. Certo: calcular o total a partir dos itens. Errado 2: guardar o produto selecionado inteiro, que é uma cópia do que já está em `products`; se o produto for editado, a cópia fica velha. Certo: guardar só o `id` e buscar o objeto na lista.*

## 15. Clean up effects and avoid race conditions

```tsx
// Bad: no cleanup; a slow old response can overwrite the newest one
useEffect(() => {
  fetchOrders(customerId).then(setOrders);
}, [customerId]);

// Good: abort the old request when customerId changes or the component unmounts
useEffect(() => {
  const controller = new AbortController();
  fetchOrders(customerId, { signal: controller.signal })
    .then(setOrders)
    .catch((error) => {
      if (error.name !== "AbortError") setError(error);
    });
  return () => controller.abort();
}, [customerId]);

// Good: subscriptions and timers are always undone
useEffect(() => {
  const id = setInterval(refresh, 30_000);
  return () => clearInterval(id);
}, [refresh]);
```

*PT: errado: sem limpeza. Você troca do cliente A para o B, a resposta de A chega depois e a tela mostra os pedidos do cliente errado (race condition). Certo: um `AbortController` cancela a requisição antiga quando o cliente muda ou o componente sai da tela; o erro de cancelamento (`AbortError`) é ignorado. Certo também: todo `setInterval` tem o seu `clearInterval` no retorno do efeito.*
