import asyncio
import sys
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from playwright.sync_api import sync_playwright, TimeoutError as PlaywrightTimeoutError

if sys.platform == "win32":
    asyncio.set_event_loop_policy(asyncio.WindowsProactorEventLoopPolicy())

app = FastAPI(title="PriceAnalyser Scraper Service")


class ScrapeRequest(BaseModel):
    url: str
    cssSelector: str


@app.get("/health")
def health():
    return {"status": "ok"}


@app.post("/scrape")
def scrape_price(req: ScrapeRequest):
    if sys.platform == "win32":
        asyncio.set_event_loop_policy(asyncio.WindowsProactorEventLoopPolicy())
    with sync_playwright() as p:
        browser = p.chromium.launch(headless=True)
        page = None
        try:
            context = browser.new_context(
                locale="pt-BR",
                user_agent=(
                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
                    "AppleWebKit/537.36 (KHTML, like Gecko) "
                    "Chrome/120.0.0.0 Safari/537.36"
                ),
            )
            page = context.new_page()
            page.goto(req.url, wait_until="domcontentloaded", timeout=25000)

            element = page.wait_for_selector(
                req.cssSelector, state="attached", timeout=10000
            )
            if element is None:
                raise HTTPException(status_code=404, detail="Seletor não encontrado")

            tag_name = element.evaluate("el => el.tagName.toLowerCase()")
            if tag_name == "meta":
                raw_price = element.get_attribute("content")
            else:
                raw_price = element.inner_text()

            if not raw_price or not raw_price.strip():
                raise HTTPException(status_code=422, detail="Elemento encontrado, mas sem valor")

            return {"rawPrice": raw_price.strip()}

        except PlaywrightTimeoutError:
            if page is not None:
                print(f"[TIMEOUT] URL atual: {page.url} | Título: {page.title()}")
            raise HTTPException(
                status_code=504,
                detail=f"Tempo esgotado esperando pelo seletor: {req.cssSelector}",
            )
        finally:
            browser.close()

