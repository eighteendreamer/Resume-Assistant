from utils.env_utils import alibailian_api_key, alibailian_base_url
import logging

logger = logging.getLogger(__name__)


try:
    from langchain_openai import ChatOpenAI

    if not alibailian_api_key or not alibailian_base_url:
        raise ValueError("API key or base URL for alibailian is missing")

    multiModel_llm = ChatOpenAI(
        model="qwen2.5-omni-7b",
        api_key=alibailian_api_key,
        base_url=alibailian_base_url,
        temperature=0.7,
        max_tokens=2048,
    )
    logger.info("multiModel_llm initialized successfully!")
except Exception as e:
    logger.error(f"Failed to initialize multiModel_llm: {e}")
    logger.warning("LLM functionality will be limited without a valid API key")
    error_message = str(e)

    class MockChatOpenAI:
        def __init__(self, reason):
            self.reason = reason

        def invoke(self, messages):
            return type("MockResponse", (), {"content": f"LLM服务当前不可用，原因：{self.reason}"})()

    multiModel_llm = MockChatOpenAI(error_message)
