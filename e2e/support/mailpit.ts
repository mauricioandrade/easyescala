import { expect, type APIRequestContext } from "@playwright/test";
import { MAILPIT_URL } from "./env";

type SearchResult = { messages: { ID: string }[] };
type Message = { Text: string };

const MAIL_TIMEOUT_MS = 30_000;

async function linkInLatestEmail(
  request: APIRequestContext,
  recipient: string,
  pathPrefix: string,
): Promise<string | undefined> {
  const search = await request.get(`${MAILPIT_URL}/api/v1/search`, { params: { query: `to:"${recipient}"` } });
  const messageId = ((await search.json()) as SearchResult).messages[0]?.ID;
  if (!messageId) return undefined;
  const message = (await (await request.get(`${MAILPIT_URL}/api/v1/message/${messageId}`)).json()) as Message;
  const link = message.Text.match(new RegExp(`https?://\\S+${pathPrefix}\\S+`))?.[0];
  return link ? new URL(link).pathname : undefined;
}

export async function linkFromLatestEmail(
  request: APIRequestContext,
  recipient: string,
  pathPrefix: string,
): Promise<string> {
  let path: string | undefined;
  await expect.poll(async () => (path = await linkInLatestEmail(request, recipient, pathPrefix)), {
    message: `waiting for an e-mail to ${recipient} with a ${pathPrefix} link`,
    timeout: MAIL_TIMEOUT_MS,
  }).toBeDefined();
  return path ?? "";
}
