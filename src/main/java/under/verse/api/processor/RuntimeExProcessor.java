package under.verse.api.processor;

import com.sun.source.util.Trees;
import com.sun.tools.javac.code.TypeTag;
import com.sun.tools.javac.processing.JavacProcessingEnvironment;
import com.sun.tools.javac.tree.JCTree;
import com.sun.tools.javac.tree.TreeMaker;
import com.sun.tools.javac.util.Context;
import com.sun.tools.javac.util.List;
import com.sun.tools.javac.util.Names;
import under.verse.api.annotation.RuntimeEx;

import javax.annotation.processing.*;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;
import javax.tools.Diagnostic;
import java.util.Set;

@SupportedAnnotationTypes("under.verse.api.annotation.RuntimeEx")
@SupportedSourceVersion(SourceVersion.RELEASE_21)
public class RuntimeExProcessor extends AbstractProcessor {
    private Trees trees;
    private TreeMaker maker;
    private Names names;

    @Override
    public synchronized void init(ProcessingEnvironment env) {
        super.init(env);
        this.trees = Trees.instance(env);
        Context context = ((JavacProcessingEnvironment) env).getContext();
        this.maker = TreeMaker.instance(context);
        this.names = Names.instance(context);
    }

    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
        for (Element el : roundEnv.getElementsAnnotatedWith(RuntimeEx.class)) {
            JCTree.JCMethodDecl method = (JCTree.JCMethodDecl) trees.getTree(el);
            if (method.body == null) {
                processingEnv.getMessager().printMessage(
                    Diagnostic.Kind.ERROR,
                    "@RuntimeEx нельзя применять к абстрактным или native методам",
                    el
                );
                continue;
            }

            JCTree.JCBlock tryBlock = maker.Block(0, method.body.stats);

            JCTree.JCVariableDecl catchParam = maker.VarDef(
                maker.Modifiers(0),
                names.fromString("1e"),
                maker.Ident(names.fromString("Throwable")),
                null
            );
            JCTree.JCNewClass ex = maker.NewClass(
                null,
                List.nil(),
                maker.Ident(names.fromString("RuntimeException")),
                List.of(maker.Literal("Произошла ошибка при выполнении"), maker.Ident(names.fromString("1e"))),
                null
            );

            JCTree.JCThrow throwStmt = maker.Throw(ex);
            JCTree.JCBlock catchBody = maker.Block(0, List.of(throwStmt));

            JCTree.JCCatch catchClause = maker.Catch(catchParam, catchBody);
            JCTree.JCTry tryCatchStmt = maker.Try(tryBlock, List.of(catchClause), null);

            method.body.stats = List.of(tryCatchStmt);
        }
        return true;
    }
}

