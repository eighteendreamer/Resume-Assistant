#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
测试导入DocumentProcessor
"""
import sys
import logging

logging.basicConfig(level=logging.DEBUG)
logger = logging.getLogger(__name__)

logger.info("Starting import test...")

try:
    logger.info("Importing DocumentProcessor...")
    from utils.document_processor import DocumentProcessor
    logger.info("DocumentProcessor imported successfully!")
    
    logger.info("Creating DocumentProcessor instance...")
    processor = DocumentProcessor()
    logger.info(f"DocumentProcessor instance created: {processor}")
    
    logger.info("Checking evaluate_graduation_paper method...")
    if hasattr(processor, 'evaluate_graduation_paper'):
        logger.info("✓ evaluate_graduation_paper method exists!")
    else:
        logger.error("✗ evaluate_graduation_paper method NOT found!")
    
    logger.info("All tests passed!")
    
except Exception as e:
    logger.error(f"Import test failed: {e}", exc_info=True)
    sys.exit(1)
