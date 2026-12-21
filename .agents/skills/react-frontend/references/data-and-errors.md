# Data and errors: examples

Examples for rules 6, 16 and 18 of [SKILL.md](../SKILL.md).
*PT: exemplos das regras 6, 16 e 18. O código fica em inglês; as linhas PT explicam cada "Bad" (errado) e "Good" (certo).*

## 6. Backend access lives in services

```tsx
// Bad
function OrderList() {
  const [orders, setOrders] = useState<Order[]>([]);
  useEffect(() => { fetch("/api/orders").then((r) => r.json()).then(setOrders); }, []);
  return <ul>{orders.map((o) => <OrderItem key={o.id} order={o} />)}</ul>;
}

// Good
// services/orderService.ts
export async function fetchOrders(): Promise<Order[]> {
  const response = await fetch(`${API_URL}/orders`);
  if (!response.ok) throw new Error(`Failed to load orders: ${response.status}`);
  return response.json();
}

// components/OrderList.tsx
function OrderList() {
  const { orders } = useOrders();
  return <ul>{orders.map((o) => <OrderItem key={o.id} order={o} />)}</ul>;
}
```

*PT: errado: o componente chama o `fetch` direto, com a URL fixa e sem tratar erro HTTP. Certo: a chamada fica no service `orderService.ts`, que monta a URL e lança erro se a resposta não for OK. O componente só usa o hook `useOrders` (regra 7) e desenha a lista.*

## 16. Handle loading, error and empty states

```tsx
// Bad: only the happy path; while loading or on error the user sees nothing
function OrderList() {
  const { orders } = useOrders();
  return <ul>{orders.map((o) => <OrderItem key={o.id} order={o} />)}</ul>;
}

// Good
function OrderList() {
  const { orders, isLoading, error } = useOrders();
  if (isLoading) return <Spinner label="Loading orders" />;
  if (error) return <ErrorMessage message="Could not load orders." />;
  if (orders.length === 0) return <EmptyState message="No orders yet." />;
  return <ul>{orders.map((o) => <OrderItem key={o.id} order={o} />)}</ul>;
}

// Good: error boundary around each view (npm install react-error-boundary)
import { ErrorBoundary } from "react-error-boundary";

<ErrorBoundary fallback={<ErrorMessage message="Something went wrong." />}>
  <OrdersView />
</ErrorBoundary>
```

*PT: errado: só o caminho feliz. Enquanto carrega, ou se der erro, a tela fica em branco e o usuário não sabe o que aconteceu. Certo: tratar os quatro casos, nesta ordem: carregando (spinner), erro (mensagem), lista vazia ("nenhum pedido ainda") e a lista. Certo também: um `ErrorBoundary` em volta de cada tela; se um componente quebrar, aparece a mensagem de erro em vez de a aplicação inteira ficar branca. Num projeto em português, os textos da interface (`label`, `message`) ficam em português.*

## 18. Split code by route with lazy and Suspense

```tsx
// Bad: every view is in the first bundle
import { OrdersView } from "./views/OrdersView";
import { ReportsView } from "./views/ReportsView";

// Good: each view is downloaded when the user opens it
const OrdersView = lazy(() => import("./views/OrdersView"));
const ReportsView = lazy(() => import("./views/ReportsView"));

function AppRoutes() {
  return (
    <Suspense fallback={<Spinner label="Loading page" />}>
      <Routes>
        <Route path="/orders" element={<OrdersView />} />
        <Route path="/reports" element={<ReportsView />} />
      </Routes>
    </Suspense>
  );
}
```

`lazy()` expects a default export: `export default function OrdersView() { ... }`.
*PT: errado: importar todas as telas no topo. O usuário baixa o código de relatórios mesmo que só abra os pedidos. Certo: `lazy()` baixa cada tela só quando a rota é aberta, e o `<Suspense>` mostra um spinner enquanto isso. Atenção: o `lazy()` exige que a tela seja exportada com `export default`.*
