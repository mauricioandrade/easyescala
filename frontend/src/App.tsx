import { Suspense, useState } from "react";
import { QueryClientProvider } from "@tanstack/react-query";
import { ErrorBoundary } from "react-error-boundary";
import { BrowserRouter } from "react-router";
import { Toaster } from "@/components/ui/sonner";
import { PageLoading } from "@/components/PageLoading";
import { ViewErrorFallback } from "@/components/ViewErrorFallback";
import { createQueryClient } from "@/utils/queryClient";
import { AppRoutes } from "./AppRoutes";

export function App() {
  const [queryClient] = useState(createQueryClient);
  return (
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>
        <ErrorBoundary FallbackComponent={ViewErrorFallback}>
          <Suspense fallback={<PageLoading />}>
            <AppRoutes />
          </Suspense>
        </ErrorBoundary>
      </BrowserRouter>
      <Toaster />
    </QueryClientProvider>
  );
}
