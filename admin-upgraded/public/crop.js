var pagestatus = 0;
var lastVisible = null;
var originalcollection = [];
var serialNumber = 0;
var paginationIndex = 0;
var CropPreviewImage = '';
var Query = firebase.firestore().collection('Reviews').orderBy('date', 'desc');

document.getElementById('NoProduct').classList.remove('d-none');
document.getElementById('cropCollection').classList.add('d-none');

function renderReviews() {
    serialNumber = 0;

    Query = firebase.firestore().collection('Crops').orderBy('sr', 'asc');

    Query.limit(10).get().then((querySnapshot) => {
        $("#cropData").empty('');
        lastVisible = querySnapshot.docs[querySnapshot.size - 1];
        return querySnapshot.docs.map((doc) => {
            return {
                docid: doc.id,
                srno: ++serialNumber,
                ...doc.data()
            }
        })
    }).then((temp) => {
        if (temp.length > 0) {
            document.getElementById('NoProduct').classList.add('d-none');
            document.getElementById('NoProduct').classList.remove('d-flex');
            document.getElementById('cropCollection').classList.remove('d-none');
            originalcollection[pagestatus] = temp;
            console.log(originalcollection);
            renderCards(originalcollection, pagestatus);
        } else {
            document.getElementById('NoProduct').classList.remove('d-none');
            document.getElementById('NoProduct').classList.add('d-flex');
            document.getElementById('cropCollection').classList.add('d-none');
        }
    })
}
renderReviews();

function renderCards(originalcollection, pagestatus) {
    originalcollection[pagestatus].forEach((data) => {
        $("#cropData").append(`
            <tr id="${data.docid}-review"> 
                <td>${data.sr}</td>
                <td id="${data.docid}-eng" >${data.english}</td>
                <td id="${data.docid}-mar">${data.marathi}</td> 
                <td><img id="${data.docid}-img" src="${data.image ? data.image : NO_Profile(data.image || '', data.english)}" style="width: 50px; height: 50px; object-fit: cover; object-position: center;" alt="${data.english}" /></td>
                <td>
                    <button type="button" onclick="editCard('${data.docid}')" data-toggle="modal" data-target="#UpdateCrop" class="btn border-0 p-1 m-1 shadow-sm rounded-2 btn-success">
                        <i class="fas fa-pen p-1"></i>
                    </button>
                </td>
            </tr>    
        `);
    })
}


{/* <button type="button" onclick="deleteCard('${data.docid}')"  class="btn border-0 p-1 m-1 shadow-sm rounded-2 btn-danger">
<i class="fas fa-trash p-1"></i>
</button> */}


function getMore() {
    if (pagestatus === paginationIndex) {
        paginationIndex++;
        pagestatus++;
        Query.startAfter(lastVisible).limit(10).get().then((querySnapshot) => {
            if (querySnapshot.size === 0) {
                document.getElementById('LoadMoreButton').disabled = false;
                swal("There is no data is available")
            }
            else {
                lastVisible = querySnapshot.docs[querySnapshot.size - 1];
                const tempcollection = querySnapshot.docs.map((doc) => {
                    return {
                        docid: doc.id,
                        srno: ++serialNumber,
                        ...doc.data()
                    }
                })
                originalcollection[pagestatus] = tempcollection;
                renderCards(originalcollection, pagestatus);
            }
        })
    }
}


// function uploadImage(value, fieldId) {

//     if (value === 'image-update') {
//         const ref = firebase.storage().ref();
//         const fileInput = document.getElementById('image-update');
//         const file = fileInput.files[0];
//         if (file) {
//             const contentType = file.type;
//             document.getElementById('cropPreview-update').src = 'https://i.gifer.com/origin/34/34338d26023e5515f6cc8969aa027bca.gif';
//             if (contentType.startsWith("image/")) {
//                 const name = file.name;


//                 const metadata = {
//                     contentType: contentType
//                 };

//                 const task = ref.child(`Crops/` + name).put(file, metadata);

//                 task
//                     .then(snapshot => snapshot.ref.getDownloadURL())
//                     .then((url) => {
//                         document.getElementById('cropPreview-update').src = url;
//                         CropPreviewImage = url;
//                         console.log(CropPreviewImage)
//                     })
//                     .catch((error) => {
//                         swal(error.message);
//                     });
//             } else {
//                 swal("Please upload a valid image or video file");
//             }
//         } else {
//             swal("Please upload a ThumbNail file");
//         }
//     }
// }

function uploadImage(value, fieldId) {
    if (value === 'image-update') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById('image-update');
        const file = fileInput.files[0];

        if (file) {
            const contentType = file.type;

            // Compress the image
            new Compressor(file, {
                quality: 0.6, // Adjust quality to ensure file size is under 100KB
                maxWidth: 800, // Optional: Adjust max width to fit your needs
                maxHeight: 800, // Optional: Adjust max height to fit your needs
                success(result) {
                    const compressedFile = result;
                    const metadata = {
                        contentType: compressedFile.type
                    };

                    document.getElementById('cropPreview-update').src = 'https://i.gifer.com/origin/34/34338d26023e5515f6cc8969aa027bca.gif';

                    if (compressedFile.size < 100 * 1024) { // Check if file is under 100KB
                        const name = compressedFile.name;
                        const task = ref.child(`Crops/` + name).put(compressedFile, metadata);

                        task
                            .then(snapshot => snapshot.ref.getDownloadURL())
                            .then((url) => {
                                document.getElementById('cropPreview-update').src = url;
                                CropPreviewImage = url;
                                console.log(CropPreviewImage);
                            })
                            .catch((error) => {
                                swal(error.message);
                            });
                    } else {
                        swal("Compressed image exceeds 100KB");
                    }
                },
                error(err) {
                    swal(err.message);
                }
            });
        } else {
            swal("Please upload a Thumbnail file");
        }
    }
}


function deleteCard(docid) {
    console.log(docid);
    swal({
        title: "Are you sure?",
        text: "Do you want to Delete this data",
        icon: "warning",
        buttons: !0,
        dangerMode: !0
    }).then(n => {
        n && firebase.firestore().collection("Reviews").doc(docid).delete().then(function () {

            document.getElementById(`${docid}-review`).remove();
            swal("Successfull", "Document Deleted ", "success")
        }).catch(function (e) {
            console.error("Error removing document: ", e)
        })
    })
}


var cropDocId = '';

function editCard(docid) {
    cropDocId = docid;
    var english = document.getElementById('english-update');
    var marathi = document.getElementById('marathi-update');
    var cropPreview = document.getElementById('cropPreview-update');

    firebase.firestore().collection('Crops').doc(cropDocId).get().then((doc) => {
        if (doc.exists) {
            english.value = doc.data().english
            marathi.value = doc.data().marathi
            CropPreviewImage = doc.data().image;
            cropPreview.src = NO_Profile(CropPreviewImage || '', doc.data().english);
        } else {
            console.log("No such documents..");
        }
    })



}

function updateCrop(buttonid) {

    if (CropPreviewImage === '') {
        // swal("Please upload review Image");
        document.getElementById('image-error-upd').classList.remove('d-none');
        return;
    }

    document.getElementById('english-error-upd').classList.add('d-none');
    document.getElementById('marathi-error-upd').classList.add('d-none');
    document.getElementById('image-error-upd').classList.add('d-none');
    document.getElementById(buttonid).innerHTML = '<i class="fas fa-spinner fa-spin mx-1"></i>';


    firebase.firestore().collection('Crops').doc(cropDocId).update({
        image: CropPreviewImage
    }).then(() => {
        document.getElementById(buttonid).innerHTML = 'Update';
        document.getElementById(`${cropDocId}-img`).src = CropPreviewImage;
        swal("successfully..", "Review Updated Successfully", 'success').then(() => {
            $("#UpdateCrop").modal('hide');
            document.getElementById('cropPreview-update').src = 'https://www.pngall.com/wp-content/uploads/2/Upload-PNG-Free-Image.png';
        })
    }).catch((error) => {
        document.getElementById(buttonid).innerHTML = 'Update';
        console.error(error.message);
    })

}




function NO_Profile(params, params1) {
    if (params !== "" || params === undefined) {
        return params;
    }
    else {
        var PriflePic;

        var english = /^[A-Za-z0-9]*$/;
        var check = params1

        if (english.test(check.charAt(0)) == true) {
            var UserName_Copy = (params1.match(/[a-zA-Z]/) || []).pop().toLowerCase();
            switch (UserName_Copy.charAt(0).toLowerCase()) {

                case 'a':
                    PriflePic = "./img/a.svg";
                    break;

                case 'b':
                    PriflePic = "./img/b.svg";
                    break;

                case 'c':
                    PriflePic = "./img/c.svg";
                    break;

                case 'd':
                    PriflePic = "./img/d.svg";
                    break;

                case 'e':
                    PriflePic = "./img/e.svg";
                    break;

                case 'f':
                    PriflePic = "./img/f.svg";
                    break;

                case 'g':
                    PriflePic = "./img/g.svg";
                    break;

                case 'h':
                    PriflePic = "./img/h.svg";
                    break;

                case 'i':
                    PriflePic = "./img/i.svg";
                    break;

                case 'j':
                    PriflePic = "./img/j.svg";
                    break;

                case 'k':
                    PriflePic = "./img/k.svg";
                    break;

                case 'l':
                    PriflePic = "./img/l.svg";
                    break;

                case 'm':
                    PriflePic = "./img/m.svg";
                    break;

                case 'n':
                    PriflePic = "./img/n.svg";
                    break;

                case 'o':
                    PriflePic = "./img/o.svg";
                    break;

                case 'p':
                    PriflePic = "./img/p.svg";
                    break;

                case 'q':
                    PriflePic = "./img/q.svg";
                    break;

                case 'r':
                    PriflePic = "./img/r.svg";
                    break;

                case 's':
                    PriflePic = "./img/s.svg";
                    break;

                case 't':
                    PriflePic = "./img/t.svg";
                    break;

                case 'u':
                    PriflePic = "./img/u.svg";
                    break;

                case 'v':
                    PriflePic = "./img/v.svg";
                    break;

                case 'w':
                    PriflePic = "./img/w.svg";
                    break;

                case 'x':
                    PriflePic = "./img/x.svg";
                    break;

                case 'y':
                    PriflePic = "./img/y.svg";
                    break;

                case 'z':
                    PriflePic = "./img/z.svg";
                    break;

            }
        }
        else {
            PriflePic = "./img/person.svg";
        }
        return PriflePic;

    }
}