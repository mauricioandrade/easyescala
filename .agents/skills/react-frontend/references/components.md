# Components: examples

Examples for rules 1, 2, 3, 10, 14 and 17 of [SKILL.md](../SKILL.md).
*PT: exemplos das regras 1, 2, 3, 10, 14 e 17. O código fica em inglês; as linhas PT explicam cada "Bad" (errado) e "Good" (certo).*

## 1. Functional components only

```tsx
// Bad
class ProductCard extends React.Component { render() { ... } }

// Good
function ProductCard({ product }: ProductCardProps) { ... }
```

*PT: errado: componente de classe (`extends React.Component`). Certo: uma função que recebe as props e devolve o JSX.*

## 2. Small, reusable components: max 30 lines

```tsx
// Bad: one ProductView with header, gallery, price, reviews and cart button (150 lines)

// Good
function ProductView({ productId }: ProductViewProps) {
  const { product, isLoading } = useProduct(productId);
  if (isLoading) return <Spinner />;
  return (
    <main>
      <ProductGallery images={product.images} />
      <ProductPrice price={product.price} />
      <AddToCartButton productId={product.id} />
      <ProductReviews productId={product.id} />
    </main>
  );
}
```

*PT: errado: uma tela de produto com cabeçalho, galeria, preço, avaliações e botão de carrinho num componente só, com 150 linhas. Certo: a tela só monta peças menores (galeria, preço, botão, avaliações), cada uma no seu componente e reaproveitável.*

## 3. No props spreading

```tsx
// Bad
<UserCard {...user} {...settings} />

// Good
<UserCard name={user.name} avatarUrl={user.avatarUrl} isOnline={user.isOnline} />

// OK: base component forwarding native attributes
function Button({ className, ...rest }: ButtonHTMLAttributes<HTMLButtonElement>) {
  return <button className={clsx("rounded-md px-4 py-2", className)} {...rest} />;
}
```

*PT: errado: espalhar objetos inteiros (`{...user}`); ninguém sabe o que o `UserCard` recebe de fato. Certo: passar cada prop pelo nome. Permitido: um componente base como o `Button`, que só repassa os atributos nativos do `<button>` (`onClick`, `disabled`, `type`...).*

## 10. Stable, unique keys in lists

```tsx
// Bad: index as key in a list that can be sorted or filtered
{todos.map((todo, index) => <TodoItem key={index} todo={todo} />)}

// Bad: new key on every render, React recreates every item
{todos.map((todo) => <TodoItem key={crypto.randomUUID()} todo={todo} />)}

// Good: stable id from the data
{todos.map((todo) => <TodoItem key={todo.id} todo={todo} />)}
```

*PT: errado 1: usar o índice como `key` numa lista que pode ser ordenada ou filtrada; ao mudar a ordem, o React troca os itens (um checkbox marcado "pula" para outra tarefa). Errado 2: gerar uma chave nova a cada renderização; o React acha que todos os itens são novos e recria tudo. Certo: o `id` que vem do dado.*

## 14. Never define a component inside another component

```tsx
// Bad: SearchInput is a new component on every render; the input loses focus while typing
function ProductFilter() {
  const [search, setSearch] = useState("");
  function SearchInput() {
    return <input value={search} onChange={(e) => setSearch(e.target.value)} />;
  }
  return <SearchInput />;
}

// Good: declared at module level, receives what it needs as props
function SearchInput({ value, onChange }: SearchInputProps) {
  return <input value={value} onChange={(e) => onChange(e.target.value)} />;
}

function ProductFilter() {
  const [search, setSearch] = useState("");
  return <SearchInput value={search} onChange={setSearch} />;
}
```

*PT: errado: `SearchInput` declarado dentro de `ProductFilter`. A cada letra digitada o filtro renderiza de novo, cria um `SearchInput` "novo", e o campo perde o foco. Certo: declarar o componente no nível do arquivo e passar o valor e o `onChange` por props.*

## 17. Composition before prop drilling; Context with care

```tsx
// Bad: Layout and Sidebar only pass `user` down, they never use it
<Layout user={user} />
function Layout({ user }: LayoutProps) { return <Sidebar user={user} />; }
function Sidebar({ user }: SidebarProps) { return <UserMenu user={user} />; }

// Good: composition, Layout receives ready-made children
<Layout sidebar={<Sidebar menu={<UserMenu user={user} />} />} />

// Good: Context for global data that changes rarely
const CurrentUserContext = createContext<User | null>(null);

export function useCurrentUser(): User {
  const user = useContext(CurrentUserContext);
  if (!user) throw new Error("useCurrentUser must be used inside CurrentUserProvider");
  return user;
}
```

*PT: errado (prop drilling): `Layout` e `Sidebar` só repassam `user` para baixo, sem usar. Certo 1 (composição): quem tem o `user` já monta o `UserMenu` e entrega pronto para o `Layout`. Certo 2: para um dado global que muda pouco (o usuário logado), um Context com um hook `useCurrentUser`, que dá erro claro se for usado fora do Provider.*
