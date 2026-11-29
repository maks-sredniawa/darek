package app.darek.listen

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class RecogniserModelTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun a_model_left_with_empty_files_and_no_marker_is_copied_again() {
        val model = RecogniserModel.unpack(context)
        val graph = File(model, "graph/Gr.fst")
        val size = graph.length()
        assertTrue(size > 0)

        graph.writeBytes(ByteArray(0))
        File(model, RecogniserModel.COMPLETE).delete()

        assertEquals(model, RecogniserModel.unpack(context))
        assertEquals(size, graph.length())
        assertTrue(File(model, RecogniserModel.COMPLETE).isFile)
    }
}
