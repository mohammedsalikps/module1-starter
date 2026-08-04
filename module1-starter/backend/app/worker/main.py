import asyncio
import logging

logger = logging.getLogger(__name__)


async def run() -> None:
    """Keep the Slice 0 worker alive; queue claiming arrives in Slice 4."""
    logger.info("Worker started; waiting for the analysis queue implementation.")
    while True:
        await asyncio.sleep(60)


def main() -> None:
    logging.basicConfig(level=logging.INFO)
    try:
        asyncio.run(run())
    except KeyboardInterrupt:
        logger.info("Worker stopped.")


if __name__ == "__main__":
    main()
