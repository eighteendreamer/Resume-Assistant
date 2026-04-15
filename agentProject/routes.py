from flask import Blueprint, render_template, request, jsonify, current_app,Response
import logging
import os
import uuid

# 设置日志
logging.basicConfig(level=logging.DEBUG)
logger = logging.getLogger(__name__)

logger.info("Routes module loading started...")

# 创建蓝图实例
bp = Blueprint('routes', __name__)

# 尝试导入并初始化依赖
multiModel_llm = None
processor = None
search_engine = None

try:
    logger.info("Importing models.my_llm...")
    from models.my_llm import multiModel_llm
    logger.info("models.my_llm imported successfully!")
    
    logger.info("Importing utils.document_processor...")
    from utils.document_processor import DocumentProcessor
    logger.info("utils.document_processor imported successfully!")
    
    logger.info("Initializing DocumentProcessor...")
    processor = DocumentProcessor()
    logger.info("DocumentProcessor initialized successfully!")
    
    logger.info("Attempting to import utils.search_engine...")
    # 尝试导入utils.search_engine模块
    try:
        import importlib
        # 动态导入utils.search_engine模块
        logger.info("Dynamically importing utils.search_engine...")
        search_engine_module = importlib.import_module('utils.search_engine')
        logger.info("utils.search_engine module imported successfully!")
        
        # 获取SearchEngine类
        logger.info("Getting SearchEngine class from module...")
        SearchEngine = search_engine_module.SearchEngine
        logger.info("SearchEngine class obtained successfully!")
        
        # 初始化SearchEngine
        logger.info("Initializing SearchEngine...")
        search_engine = SearchEngine()
        logger.info("SearchEngine initialized successfully!")
    except Exception as e:
        logger.error(f"Failed to import or initialize SearchEngine: {e}")
        import traceback
        traceback.print_exc()
        logger.warning("Search functionality will be limited without SearchEngine")
    
    logger.info("Routes module loading completed successfully!")
except Exception as e:
    logger.error(f"Error loading routes module: {e}")
    import traceback
    traceback.print_exc()


@bp.route('/')
def index():
    return render_template('index.html')


@bp.route('/api/upload', methods=['POST'])
def upload_file():
    """上传文件并处理"""
    if 'file' not in request.files:
        return jsonify({'error': 'No file part'})

    file = request.files['file']
    if file.filename == '':
        return jsonify({'error': 'No selected file'})

    if file:
        # 生成唯一文件名
        filename = str(uuid.uuid4()) + '_' + file.filename
        filepath = os.path.join(current_app.config['UPLOAD_FOLDER'], filename)
        file.save(filepath)

        try:
            # 解析文档
            chunks = processor.process_document(filepath)

            # 将文档添加到搜索引擎
            search_engine.add_document(filename, chunks)

            return jsonify({'message': 'File uploaded and processed successfully', 'filename': filename})
        except Exception as e:
            return jsonify({'error': f'Error processing file: {str(e)}'})
    return None


@bp.route('/api/evaluate/paper', methods=['POST'])
def evaluate_paper():
    """评估毕业论文并返回评分"""
    try:
        # 检查processor是否已初始化
        if processor is None:
            logger.error("DocumentProcessor not initialized!")
            return jsonify({'error': 'DocumentProcessor not initialized. Please check server logs.'}), 500
        
        data = request.json
        attachmentName = data.get('attachmentName')
        attachmentUrl = data.get('attachmentUrl')
        
        logger.info(f"Evaluating paper: {attachmentName}")
        logger.info(f"File URL: {attachmentUrl}")
        
        if not attachmentName or not attachmentUrl:
            return jsonify({'error': 'Missing attachmentName or attachmentUrl'}), 400
        
        # 评估毕业论文，传递原始文件名
        evaluation = processor.evaluate_graduation_paper(attachmentUrl, original_filename=attachmentName)
        
        logger.info(f"Evaluation result: {evaluation}")
        
        response = jsonify({
            'message': 'Paper evaluated successfully',
            'filename': attachmentName,
            'evaluation': evaluation
        })
        response.headers.add('Content-Type', 'application/json; charset=utf-8')
        return response
    except Exception as e:
        logger.error(f"Error evaluating paper: {e}", exc_info=True)
        return jsonify({'error': f'Error evaluating paper: {str(e)}'}), 500
        # finally:
        #     # 清理临时文件
        #     if 'temp_file_path' in locals() and os.path.exists(temp_file_path):
        #         os.remove(temp_file_path)


@bp.route('/api/chat', methods=['POST'])
def chat():
    """与多模型聊天接口"""
    data = request.get_json()
    query = data.get('query', '')
    model = data.get('model', 'llama2')

    if not query:
        return jsonify({'error': 'No query provided'})

    try:
        # 搜索相关文档
        search_results = search_engine.search(query, k=3)

        # 构建上下文
        context = "\n".join(
            [f"[Document Chunk {i + 1}]: {result.page_content}" for i, result in enumerate(search_results)])

        # 使用multiModel_llm生成响应
        if context:
            full_prompt = f"Context: {context}\n\nQuestion: {query}\n\nAnswer:"
        else:
            full_prompt = query

        # 构建消息列表
        messages = [
            {"role": "user", "content": full_prompt}
        ]

        # 调用multiModel_llm生成响应
        response = multiModel_llm.invoke(messages)
        response_text = response.content

        return jsonify({'response': response_text, 'context': context})
    except Exception as e:
        return jsonify({'error': f'Error generating response: {str(e)}'})


@bp.route('/api/models', methods=['GET'])
def get_models():
    """获取支持的模型列表"""
    try:
        # multiModel_llm是一个特定的模型实例，不支持获取可用模型列表
        # 返回当前使用的模型名称
        models = ['qwen2.5-omni-7b']  # 这是multiModel_llm配置的模型
        return jsonify({'models': models})
    except Exception as e:
        return jsonify({'error': f'Error getting models: {str(e)}'})


@bp.route('/api/search', methods=['POST'])
def search():
    """搜索文档并返回结果"""
    data = request.get_json()
    query = data.get('query', '')

    if not query:
        return jsonify({'error': 'No query provided'})

    try:
        results = search_engine.search(query, k=5)
        search_results = [{
            'content': result.page_content,
            'metadata': result.metadata
        } for result in results]

        return jsonify({'results': search_results})
    except Exception as e:
        return jsonify({'error': f'Error searching: {str(e)}'})


@bp.route('/api/documents', methods=['GET'])
def get_documents():
    """获取已上传的文档列表"""
    try:
        # 获取上传目录中的所有文件
        upload_dir = current_app.config['UPLOAD_FOLDER']
        documents = []

        if os.path.exists(upload_dir):
            # 遍历上传目录
            for filename in os.listdir(upload_dir):
                filepath = os.path.join(upload_dir, filename)
                if os.path.isfile(filepath):
                    # 获取文件的基本信息
                    file_stats = os.stat(filepath)

                    # 解析文件名，获取原始文件名（去掉UUID前缀）
                    if '_' in filename:
                        original_filename = filename.split('_', 1)[1]
                    else:
                        original_filename = filename

                    # 获取文件扩展名
                    _, extension = os.path.splitext(original_filename)
                    extension = extension.lstrip('.') if extension else ''

                    documents.append({
                        'filename': filename,
                        'original_filename': original_filename,
                        'size': file_stats.st_size,
                        'upload_time': file_stats.st_ctime,
                        'extension': extension
                    })

        # 按上传时间排序，最新的在前面
        documents.sort(key=lambda x: x['upload_time'], reverse=True)

        return jsonify({'documents': documents})
    except Exception as e:
        return jsonify({'error': f'Error getting documents: {str(e)}'})


@bp.route('/api/documents/<filename>', methods=['DELETE'])
def delete_document(filename):
    """删除指定的文档"""
    try:
        # 构建文件路径
        filepath = os.path.join(current_app.config['UPLOAD_FOLDER'], filename)

        # 检查文件是否存在
        if not os.path.exists(filepath):
            return jsonify({'error': 'Document not found'})

        # 从上传目录中删除文件
        os.remove(filepath)

        # 从搜索引擎中删除文档
        search_engine.delete_document(filename)

        # 解析文件名，获取原始文件名（去掉UUID前缀）
        if '_' in filename:
            original_filename = filename.split('_', 1)[1]
        else:
            original_filename = filename

        return jsonify({'success': True, 'message': f'Document {original_filename} deleted successfully'})
    except Exception as e:
        return jsonify({'error': f'Error deleting document: {str(e)}'})
